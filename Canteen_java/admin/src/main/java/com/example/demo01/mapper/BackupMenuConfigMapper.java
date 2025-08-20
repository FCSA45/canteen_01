package com.example.demo01.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.entity.menu.BackupMenuConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 备用菜单配置Mapper接口
 */
@Mapper
public interface BackupMenuConfigMapper extends BaseMapper<BackupMenuConfig> {

    /**
     * 查询活跃的备用菜单配置
     */
    List<BackupMenuConfig> selectActiveBackupMenu(@Param("restaurantId") Long restaurantId,
                                                  @Param("windowId") Long windowId,
                                                  @Param("mealType") String mealType,
                                                  @Param("currentDate") LocalDate currentDate);

    /**
     * 查询备用菜单配置详情（包含菜品信息）
     */
    List<BackupMenuConfig> selectBackupMenuWithDishes(@Param("restaurantId") Long restaurantId,
                                                       @Param("windowId") Long windowId,
                                                       @Param("mealType") String mealType,
                                                       @Param("backupName") String backupName);

    /**
     * 批量插入备用菜单配置
     */
    int batchInsert(@Param("list") List<BackupMenuConfig> configs);

    /**
     * 根据条件查询备用菜单统计
     */
    List<java.util.Map<String, Object>> selectBackupMenuStats(@Param("restaurantId") Long restaurantId,
                                                               @Param("backupType") String backupType);
}
