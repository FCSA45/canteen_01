package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo01.pojo.Materials;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 35112
* @description 针对表【materials(物料管理表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity mybatis.pojo.Materials
*/
@Mapper
public interface MaterialsMapper extends BaseMapper<Materials> {
    
    /**
     * 分页查询物料，支持条件筛选
     *
     * @param page 分页信息
     * @param name 物料名称，可选
     * @param category 物料分类，可选
     * @param status 库存状态，可选 (sufficient/warning/insufficient)
     * @return 分页后的物料列表
     */
    IPage<Materials> selectMaterialsPage(
            Page<Materials> page, 
            @Param("name") String name, 
            @Param("category") String category, 
            @Param("status") String status);
    
    /**
     * 根据条件查询所有符合条件的物料（用于导出）
     *
     * @param name 物料名称，可选
     * @param category 物料分类，可选
     * @param status 库存状态，可选
     * @return 符合条件的物料列表
     */
    List<Materials> selectMaterialsForExport(
            @Param("name") String name, 
            @Param("category") String category, 
            @Param("status") String status);
}




