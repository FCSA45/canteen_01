/**
 * 图片优化工具
 * 提供图片压缩和WebP格式转换功能
 */

/**
 * 检查浏览器是否支持WebP格式
 * @returns {Promise<boolean>} 是否支持WebP
 */
export const checkWebpSupport = () => {
  return new Promise(resolve => {
    const webpImg = new Image();
    webpImg.onload = function() {
      // 图片加载成功表示浏览器支持WebP
      const result = (webpImg.width > 0) && (webpImg.height > 0);
      resolve(result);
    };
    webpImg.onerror = function() {
      // 图片加载失败表示浏览器不支持WebP
      resolve(false);
    };
    // 使用base64编码的1x1像素WebP图片进行测试
    webpImg.src = 'data:image/webp;base64,UklGRiQAAABXRUJQVlA4IBgAAAAwAQCdASoBAAEAAwA0JaQAA3AA/vuUAAA=';
  });
};

/**
 * 将图片转换为WebP格式
 * @param {File|Blob|string} image 图片文件、Blob对象或图片URL
 * @param {number} quality 压缩质量，0-1之间
 * @returns {Promise<Blob>} WebP格式的图片Blob
 */
export const convertToWebP = async (image, quality = 0.8) => {
  // 如果浏览器不支持WebP，返回原图
  const isWebPSupported = await checkWebpSupport();
  if (!isWebPSupported) {
    console.warn('浏览器不支持WebP格式，将使用原始格式');
    if (image instanceof Blob || image instanceof File) {
      return image;
    }
    // 如果是URL，先获取图片数据
    const response = await fetch(image);
    return await response.blob();
  }

  return new Promise(async (resolve, reject) => {
    try {
      // 根据输入类型获取图像对象
      let img = new Image();
      
      if (typeof image === 'string') {
        // 如果是URL，直接设置src
        img.src = image;
      } else {
        // 如果是File或Blob，转换为URL
        img.src = URL.createObjectURL(image);
      }
      
      img.onload = () => {
        // 创建Canvas
        const canvas = document.createElement('canvas');
        canvas.width = img.width;
        canvas.height = img.height;
        
        // 绘制图片
        const ctx = canvas.getContext('2d');
        ctx.drawImage(img, 0, 0);
        
        // 转换为WebP格式
        try {
          canvas.toBlob((blob) => {
            if (blob) {
              resolve(blob);
            } else {
              console.warn('WebP转换失败，使用原始格式');
              if (image instanceof Blob || image instanceof File) {
                resolve(image);
              } else {
                // 如果是URL，获取原始图片数据
                fetch(image)
                  .then(response => response.blob())
                  .then(resolve)
                  .catch(reject);
              }
            }
            
            // 如果是Blob URL，释放内存
            if (image instanceof Blob || image instanceof File) {
              URL.revokeObjectURL(img.src);
            }
          }, 'image/webp', quality);
        } catch (e) {
          console.error('WebP转换出错:', e);
          reject(e);
        }
      };
      
      img.onerror = (error) => {
        console.error('图片加载失败:', error);
        reject(new Error('图片加载失败'));
      };
    } catch (error) {
      console.error('WebP转换过程出错:', error);
      reject(error);
    }
  });
};

/**
 * 压缩图片
 * @param {File|Blob|string} image 图片文件、Blob对象或图片URL
 * @param {Object} options 压缩选项
 * @param {number} options.maxWidth 最大宽度
 * @param {number} options.maxHeight 最大高度
 * @param {number} options.quality 压缩质量，0-1之间
 * @param {boolean} options.convertToWebP 是否转换为WebP格式
 * @returns {Promise<Blob>} 压缩后的图片Blob
 */
export const compressImage = async (image, options = {}) => {
  const {
    maxWidth = 1200,
    maxHeight = 1200,
    quality = 0.8,
    convertToWebP: toWebP = true
  } = options;
  
  return new Promise(async (resolve, reject) => {
    try {
      // 根据输入类型获取图像对象
      let img = new Image();
      
      if (typeof image === 'string') {
        // 如果是URL，直接设置src
        img.src = image;
      } else {
        // 如果是File或Blob，转换为URL
        img.src = URL.createObjectURL(image);
      }
      
      img.onload = () => {
        // 计算压缩后的尺寸
        let width = img.width;
        let height = img.height;
        
        if (width > maxWidth) {
          height = Math.floor(height * (maxWidth / width));
          width = maxWidth;
        }
        
        if (height > maxHeight) {
          width = Math.floor(width * (maxHeight / height));
          height = maxHeight;
        }
        
        // 创建Canvas
        const canvas = document.createElement('canvas');
        canvas.width = width;
        canvas.height = height;
        
        // 绘制图片
        const ctx = canvas.getContext('2d');
        ctx.drawImage(img, 0, 0, width, height);
        
        // 确定输出格式
        const outputFormat = toWebP ? 'image/webp' : (image.type || 'image/jpeg');
        
        // 转换为Blob
        canvas.toBlob((blob) => {
          if (blob) {
            resolve(blob);
          } else {
            console.warn('图片压缩失败，使用原始格式');
            if (image instanceof Blob || image instanceof File) {
              resolve(image);
            } else {
              // 如果是URL，获取原始图片数据
              fetch(image)
                .then(response => response.blob())
                .then(resolve)
                .catch(reject);
            }
          }
          
          // 如果是Blob URL，释放内存
          if (image instanceof Blob || image instanceof File) {
            URL.revokeObjectURL(img.src);
          }
        }, outputFormat, quality);
      };
      
      img.onerror = (error) => {
        console.error('图片加载失败:', error);
        reject(new Error('图片加载失败'));
      };
    } catch (error) {
      console.error('图片压缩过程出错:', error);
      reject(error);
    }
  });
};

/**
 * 创建缩略图
 * @param {File|Blob|string} image 图片文件、Blob对象或图片URL
 * @param {Object} options 缩略图选项
 * @param {number} options.width 缩略图宽度
 * @param {number} options.height 缩略图高度
 * @param {number} options.quality 压缩质量，0-1之间
 * @param {boolean} options.convertToWebP 是否转换为WebP格式
 * @returns {Promise<Blob>} 缩略图Blob
 */
export const createThumbnail = async (image, options = {}) => {
  const {
    width = 200,
    height = 200,
    quality = 0.7,
    convertToWebP: toWebP = true
  } = options;
  
  return compressImage(image, {
    maxWidth: width,
    maxHeight: height,
    quality,
    convertToWebP: toWebP
  });
};

export default {
  checkWebpSupport,
  convertToWebP,
  compressImage,
  createThumbnail
}; 