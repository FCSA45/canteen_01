package com.example.demo01.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.entity.admin.AdminNote;
import com.example.demo01.dto.NoteDTO;

import java.util.List;

/**
 * 便签服务接口
 * 
 * @author Admin
 * @since 2024-12-20
 */
public interface NotesService extends IService<AdminNote> {

    /**
     * 获取用户便签列表
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 便签列表
     */
    List<NoteDTO> getUserNotes(Long userId, String userType);

    /**
     * 获取用户置顶便签
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 置顶便签列表
     */
    List<NoteDTO> getPinnedNotes(Long userId, String userType);

    /**
     * 根据分类获取便签
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @param category 分类
     * @return 便签列表
     */
    List<NoteDTO> getNotesByCategory(Long userId, String userType, String category);

    /**
     * 创建便签
     * 
     * @param noteDTO 便签数据
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 创建的便签
     */
    NoteDTO createNote(NoteDTO noteDTO, Long userId, String userType);

    /**
     * 更新便签
     * 
     * @param id 便签ID
     * @param noteDTO 便签数据
     * @param userId 用户ID
     * @return 更新的便签
     */
    NoteDTO updateNote(Long id, NoteDTO noteDTO, Long userId);

    /**
     * 删除便签
     * 
     * @param id 便签ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean deleteNote(Long id, Long userId);

    /**
     * 批量删除便签
     * 
     * @param ids 便签ID列表
     * @param userId 用户ID
     * @return 删除成功的数量
     */
    int batchDeleteNotes(List<Long> ids, Long userId);

    /**
     * 置顶/取消置顶便签
     * 
     * @param id 便签ID
     * @param isPinned 是否置顶
     * @param userId 用户ID
     * @return 是否操作成功
     */
    boolean togglePin(Long id, Boolean isPinned, Long userId);

    /**
     * 更新便签状态
     * 
     * @param id 便签ID
     * @param status 状态
     * @param userId 用户ID
     * @return 是否操作成功
     */
    boolean updateNoteStatus(Long id, String status, Long userId);

    /**
     * 获取便签详情
     * 
     * @param id 便签ID
     * @param userId 用户ID
     * @return 便签详情
     */
    NoteDTO getNoteDetail(Long id, Long userId);

    /**
     * 获取用户所有便签（包括隐藏的已完成便签）
     * 用于管理和统计目的
     * 
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 所有便签列表
     */
    List<NoteDTO> getAllUserNotes(Long userId, String userType);

    /**
     * 标记便签为已完成
     * 
     * @param id 便签ID
     * @param userId 用户ID
     * @return 是否操作成功
     */
    boolean markNoteCompleted(Long id, Long userId);

    /**
     * 标记便签为活跃状态
     * 
     * @param id 便签ID
     * @param userId 用户ID
     * @return 是否操作成功
     */
    boolean markNoteActive(Long id, Long userId);
} 