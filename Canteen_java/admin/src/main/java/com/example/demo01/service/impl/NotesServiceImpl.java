package com.example.demo01.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.entity.admin.AdminNote;
import com.example.demo01.dto.NoteDTO;
import com.example.demo01.mapper.NotesMapper;
import com.example.demo01.service.NotesService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Objects;

/**
 * 便签服务实现类
 * 
 * @author Admin
 * @since 2024-12-20
 */
@Service
@Transactional
public class NotesServiceImpl extends ServiceImpl<NotesMapper, AdminNote> implements NotesService {

    private static final Logger log = LoggerFactory.getLogger(NotesServiceImpl.class);

    @Override
    public List<NoteDTO> getUserNotes(Long userId, String userType) {
        try {
            // 使用新的可见性过滤查询，隐藏昨日及之前完成的便签
            List<AdminNote> notes = baseMapper.selectVisibleNotes(userId, userType);
            log.info("获取用户可见便签列表成功，用户ID: {}, 用户类型: {}, 便签数量: {}", userId, userType, notes.size());
            return notes.stream().map(this::convertToDTO).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取用户便签列表失败，用户ID: {}, 用户类型: {}, 错误信息: {}", userId, userType, e.getMessage(), e);
            return List.of(); // 返回空列表而不是抛异常
        }
    }

    @Override
    public List<NoteDTO> getPinnedNotes(Long userId, String userType) {
        try {
            // 使用新的可见性过滤查询，隐藏昨日及之前完成的便签
            List<AdminNote> notes = baseMapper.selectVisiblePinnedNotes(userId, userType);
            log.info("获取用户可见置顶便签成功，用户ID: {}, 用户类型: {}, 便签数量: {}", userId, userType, notes.size());
            return notes.stream().map(this::convertToDTO).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取用户置顶便签失败，用户ID: {}, 用户类型: {}, 错误信息: {}", userId, userType, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public List<NoteDTO> getNotesByCategory(Long userId, String userType, String category) {
        try {
            // 使用新的可见性过滤查询，隐藏昨日及之前完成的便签
            List<AdminNote> notes = baseMapper.selectVisibleNotesByCategory(userId, userType, category);
            log.info("按分类获取可见便签成功，用户ID: {}, 用户类型: {}, 分类: {}, 便签数量: {}", userId, userType, category, notes.size());
            return notes.stream().map(this::convertToDTO).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("按分类获取便签失败，用户ID: {}, 用户类型: {}, 分类: {}, 错误信息: {}", userId, userType, category, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public NoteDTO createNote(NoteDTO noteDTO, Long userId, String userType) {
        try {
            if (!StringUtils.hasText(noteDTO.getContent())) {
                throw new RuntimeException("便签内容不能为空");
            }
            
            AdminNote note = new AdminNote();
            BeanUtils.copyProperties(noteDTO, note);
            note.setUserId(userId);
            note.setUserType(userType);

            note.setCreatedAt(LocalDateTime.now());
            note.setUpdatedAt(LocalDateTime.now());
            
            // 只设置必要的默认值，其他字段依赖数据库默认值
            // 数据库已设置的默认值：category='general', priority=1, color='#409EFF', 
            // is_pinned=0, status='active', sort=0, is_reminded=0, view_count=0
            
            // 处理标签字段：将List转换为逗号分隔的字符串
            if (noteDTO.getTags() != null && !noteDTO.getTags().isEmpty()) {
                note.setTags(String.join(",", noteDTO.getTags()));
            }
            
            this.save(note);
            log.info("创建便签成功，便签ID: {}, 用户ID: {}, 标题: {}", note.getId(), userId, note.getTitle());
            return convertToDTO(note);
        } catch (Exception e) {
            log.error("创建便签失败，用户ID: {}, 错误信息: {}", userId, e.getMessage(), e);
            throw new RuntimeException("创建便签失败：" + e.getMessage());
        }
    }

    @Override
    public NoteDTO updateNote(Long id, NoteDTO noteDTO, Long userId) {
        try {
            AdminNote existingNote = baseMapper.selectByIdAndUserId(id, userId);
            if (existingNote == null) {
                log.warn("更新便签失败，便签不存在或无权限，便签ID: {}, 用户ID: {}", id, userId);
                return null;
            }
            
            if (!StringUtils.hasText(noteDTO.getContent())) {
                throw new RuntimeException("便签内容不能为空");
            }
            
            // 保留原有的系统字段
            String originalUserType = existingNote.getUserType();
            LocalDateTime originalCreatedAt = existingNote.getCreatedAt();
            
            BeanUtils.copyProperties(noteDTO, existingNote, "id", "userId", "userType", "createdAt", "viewCount");
            
            // 恢复系统字段
            existingNote.setUserType(originalUserType);
            existingNote.setCreatedAt(originalCreatedAt);
            existingNote.setUpdatedAt(LocalDateTime.now());
            
            // 处理标签字段：将List转换为逗号分隔的字符串
            if (noteDTO.getTags() != null && !noteDTO.getTags().isEmpty()) {
                existingNote.setTags(String.join(",", noteDTO.getTags()));
            } else {
                existingNote.setTags(null);
            }
            
            this.updateById(existingNote);
            log.info("更新便签成功，便签ID: {}, 用户ID: {}, 标题: {}", id, userId, existingNote.getTitle());
            return convertToDTO(existingNote);
        } catch (Exception e) {
            log.error("更新便签失败，便签ID: {}, 用户ID: {}, 错误信息: {}", id, userId, e.getMessage(), e);
            throw new RuntimeException("更新便签失败：" + e.getMessage());
        }
    }

    @Override
    public boolean deleteNote(Long id, Long userId) {
        try {
            // 验证便签是否存在且属于当前用户
            AdminNote note = baseMapper.selectByIdAndUserId(id, userId);
            if (note == null) {
                log.warn("删除便签失败，便签不存在或无权限，便签ID: {}, 用户ID: {}", id, userId);
                return false;
            }
            
            // 软删除
            note.setDeletedAt(LocalDateTime.now());
            note.setUpdatedAt(LocalDateTime.now());
            boolean success = updateById(note);
            
            if (success) {
                log.info("删除便签成功，便签ID: {}, 用户ID: {}, 标题: {}", id, userId, note.getTitle());
            }
            return success;
        } catch (Exception e) {
            log.error("删除便签失败，便签ID: {}, 用户ID: {}, 错误信息: {}", id, userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int batchDeleteNotes(List<Long> ids, Long userId) {
        try {
            if (ids == null || ids.isEmpty()) {
                log.warn("批量删除便签失败，便签ID列表为空，用户ID: {}", userId);
                return 0;
            }
            
            // 验证所有便签都属于当前用户
            List<AdminNote> notes = ids.stream()
                .map(id -> baseMapper.selectByIdAndUserId(id, userId))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
            
            if (notes.isEmpty()) {
                log.warn("批量删除便签失败，没有找到有效的便签，便签IDs: {}, 用户ID: {}", ids, userId);
                return 0;
            }
            
            int deletedCount = baseMapper.batchDelete(
                notes.stream().map(AdminNote::getId).collect(Collectors.toList()), 
                userId
            );
            
            log.info("批量删除便签成功，删除数量: {}, 用户ID: {}", deletedCount, userId);
            return deletedCount;
        } catch (Exception e) {
            log.error("批量删除便签失败，便签IDs: {}, 用户ID: {}, 错误信息: {}", ids, userId, e.getMessage(), e);
            return 0;
        }
    }

    @Override
    public boolean togglePin(Long id, Boolean isPinned, Long userId) {
        try {
            // 验证便签是否存在且属于当前用户
            AdminNote note = baseMapper.selectByIdAndUserId(id, userId);
            if (note == null) {
                log.warn("切换置顶状态失败，便签不存在或无权限，便签ID: {}, 用户ID: {}", id, userId);
                return false;
            }
            
            boolean success = baseMapper.updatePinned(id, isPinned, userId) > 0;
            if (success) {
                log.info("切换便签置顶状态成功，便签ID: {}, 用户ID: {}, 置顶状态: {}", id, userId, isPinned);
            }
            return success;
        } catch (Exception e) {
            log.error("切换便签置顶状态失败，便签ID: {}, 用户ID: {}, 错误信息: {}", id, userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean updateNoteStatus(Long id, String status, Long userId) {
        try {
            // 验证便签是否存在且属于当前用户
            AdminNote note = baseMapper.selectByIdAndUserId(id, userId);
            if (note == null) {
                log.warn("更新便签状态失败，便签不存在或无权限，便签ID: {}, 用户ID: {}", id, userId);
                return false;
            }
            
            // 当状态变为completed时，记录完成时间；否则清空完成时间
            LocalDateTime completedAt = "completed".equals(status) ? LocalDateTime.now() : null;
            
            boolean success = baseMapper.updateStatusWithCompletedTime(id, status, userId, completedAt) > 0;
            if (success) {
                log.info("更新便签状态成功，便签ID: {}, 用户ID: {}, 新状态: {}, 完成时间: {}", 
                        id, userId, status, completedAt);
            }
            return success;
        } catch (Exception e) {
            log.error("更新便签状态失败，便签ID: {}, 用户ID: {}, 错误信息: {}", id, userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public NoteDTO getNoteDetail(Long id, Long userId) {
        try {
            AdminNote note = baseMapper.selectByIdAndUserId(id, userId);
            if (note == null) {
                log.warn("获取便签详情失败，便签不存在或无权访问，便签ID: {}, 用户ID: {}", id, userId);
                return null;
            }
            
            // 更新查看信息
            baseMapper.updateViewInfo(id, userId);
            
            log.info("获取便签详情成功，便签ID: {}, 用户ID: {}, 标题: {}", id, userId, note.getTitle());
            return convertToDTO(note);
        } catch (Exception e) {
            log.error("获取便签详情失败，便签ID: {}, 用户ID: {}, 错误信息: {}", id, userId, e.getMessage(), e);
            return null;
        }
    }

    /**
     * 实体转DTO
     * 处理数据库实体到前端DTO的转换，特别是标签字段的格式转换
     */
    private NoteDTO convertToDTO(AdminNote note) {
        NoteDTO dto = new NoteDTO();
        BeanUtils.copyProperties(note, dto);
        
        // 处理标签字段转换：数据库存储为逗号分隔字符串，前端需要List格式
        if (StringUtils.hasText(note.getTags())) {
            String[] tagArray = note.getTags().split(",");
            dto.setTags(List.of(tagArray));
        } else {
            dto.setTags(List.of());
        }
        
        return dto;
    }

    @Override
    public List<NoteDTO> getAllUserNotes(Long userId, String userType) {
        try {
            // 使用原始查询方法，获取所有便签（包括隐藏的已完成便签）
            List<AdminNote> notes = baseMapper.selectByUserId(userId, userType);
            log.info("获取用户所有便签成功，用户ID: {}, 用户类型: {}, 便签数量: {}", userId, userType, notes.size());
            return notes.stream().map(this::convertToDTO).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取用户所有便签失败，用户ID: {}, 用户类型: {}, 错误信息: {}", userId, userType, e.getMessage(), e);
            return List.of();
        }
    }

    @Override
    public boolean markNoteCompleted(Long id, Long userId) {
        try {
            return updateNoteStatus(id, "completed", userId);
        } catch (Exception e) {
            log.error("标记便签完成失败，便签ID: {}, 用户ID: {}, 错误信息: {}", id, userId, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean markNoteActive(Long id, Long userId) {
        try {
            return updateNoteStatus(id, "active", userId);
        } catch (Exception e) {
            log.error("标记便签活跃失败，便签ID: {}, 用户ID: {}, 错误信息: {}", id, userId, e.getMessage(), e);
            return false;
        }
    }
} 