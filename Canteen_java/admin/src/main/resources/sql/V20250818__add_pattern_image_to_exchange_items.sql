-- 添加奖品附加图案字段：pattern_image
ALTER TABLE exchange_items
    ADD COLUMN pattern_image VARCHAR(512) NULL COMMENT '奖品附加图案URL' AFTER image;
