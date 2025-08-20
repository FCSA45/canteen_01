package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo01.pojo.MaterialRecords;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
* @author 35112
* @description 针对表【material_records(库存记录表)】的数据库操作Mapper
* @createDate 2025-05-30 00:26:51
* @Entity mybatis.pojo.MaterialRecords
*/
@Mapper
public interface MaterialRecordsMapper extends BaseMapper<MaterialRecords> {
    
    /**
     * 分页查询特定物料的操作记录
     *
     * @param page 分页信息
     * @param materialId 物料ID
     * @return 分页后的物料操作记录
     */
    IPage<MaterialRecords> selectRecordsByMaterialId(
            Page<MaterialRecords> page, 
            @Param("materialId") Long materialId);
}




