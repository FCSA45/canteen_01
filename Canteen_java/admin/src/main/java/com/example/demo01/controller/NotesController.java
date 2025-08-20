package com.example.demo01.controller;

import com.example.demo01.dto.NoteDTO;
import com.example.demo01.service.NotesService;
import com.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 便签管理控制器
 * 
 * @author Admin
 * @since 2024-12-20
 */
@Slf4j
@RestController
@RequestMapping("/admin/notes")
@RequiredArgsConstructor
@Tag(name = "便签管理", description = "管理员便签功能")
public class NotesController {

    private final NotesService notesService;

    /**
     * 从请求中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        // 从JWT拦截器设置的请求属性中获取用户ID
        Object userIdAttr = request.getAttribute("currentUserId");
        if (userIdAttr != null) {
            return (Long) userIdAttr;
        }
        
        // 开发环境降级处理：如果没有JWT认证，使用默认用户ID
        log.warn("未找到JWT认证的用户ID，使用默认用户ID 1（仅开发环境）");
        return 1L;
    }

    @GetMapping("/list")
    @Operation(summary = "获取便签列表", description = "获取当前用户的便签列表")
    public Result<List<NoteDTO>> getNoteList(@RequestParam(defaultValue = "admin") String userType,
                                            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("获取用户便签列表，用户ID: {}, 用户类型: {}", userId, userType);
            
            List<NoteDTO> notes = notesService.getUserNotes(userId, userType);
            return Result.success(notes);
        } catch (Exception e) {
            log.error("获取便签列表失败", e);
            return Result.error("获取便签列表失败：" + e.getMessage());
        }
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有便签", description = "获取当前用户的所有便签（包括隐藏的已完成便签）")
    public Result<List<NoteDTO>> getAllNotes(@RequestParam(defaultValue = "admin") String userType,
                                            HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("获取用户所有便签，用户ID: {}, 用户类型: {}", userId, userType);
            
            List<NoteDTO> notes = notesService.getAllUserNotes(userId, userType);
            return Result.success(notes);
        } catch (Exception e) {
            log.error("获取所有便签失败", e);
            return Result.error("获取所有便签失败：" + e.getMessage());
        }
    }

    @GetMapping("/pinned")
    @Operation(summary = "获取置顶便签", description = "获取当前用户的置顶便签")
    public Result<List<NoteDTO>> getPinnedNotes(@RequestParam(defaultValue = "admin") String userType,
                                               HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("获取用户置顶便签，用户ID: {}, 用户类型: {}", userId, userType);
            
            List<NoteDTO> notes = notesService.getPinnedNotes(userId, userType);
            return Result.success(notes);
        } catch (Exception e) {
            log.error("获取置顶便签失败", e);
            return Result.error("获取置顶便签失败：" + e.getMessage());
        }
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "按分类获取便签", description = "根据分类获取便签列表")
    public Result<List<NoteDTO>> getNotesByCategory(@PathVariable String category,
                                                   @RequestParam(defaultValue = "admin") String userType,
                                                   HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("按分类获取便签，用户ID: {}, 用户类型: {}, 分类: {}", userId, userType, category);
            
            List<NoteDTO> notes = notesService.getNotesByCategory(userId, userType, category);
            return Result.success(notes);
        } catch (Exception e) {
            log.error("按分类获取便签失败", e);
            return Result.error("按分类获取便签失败：" + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取便签详情", description = "根据ID获取便签详细信息")
    public Result<NoteDTO> getNoteDetail(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("获取便签详情，便签ID: {}, 用户ID: {}", id, userId);
            
            NoteDTO note = notesService.getNoteDetail(id, userId);
            if (note == null) {
                return Result.error("便签不存在或无权访问");
            }
            return Result.success(note);
        } catch (Exception e) {
            log.error("获取便签详情失败", e);
            return Result.error("获取便签详情失败：" + e.getMessage());
        }
    }

    @PostMapping
    @Operation(summary = "创建便签", description = "创建新的便签")
    public Result<NoteDTO> createNote(@RequestBody NoteDTO noteDTO,
                                     @RequestParam(defaultValue = "admin") String userType,
                                     HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("创建便签，用户ID: {}, 用户类型: {}, 便签内容: {}", userId, userType, noteDTO.getContent());
            
            // 验证必填字段
            if (noteDTO.getContent() == null || noteDTO.getContent().trim().isEmpty()) {
                return Result.error("便签内容不能为空");
            }
            
            NoteDTO result = notesService.createNote(noteDTO, userId, userType);
            return Result.success(result);
        } catch (Exception e) {
            log.error("创建便签失败", e);
            return Result.error("创建便签失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新便签", description = "更新指定便签的信息")
    public Result<NoteDTO> updateNote(@PathVariable Long id, 
                                     @RequestBody NoteDTO noteDTO,
                                     HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("更新便签，便签ID: {}, 用户ID: {}", id, userId);
            
            // 验证必填字段
            if (noteDTO.getContent() == null || noteDTO.getContent().trim().isEmpty()) {
                return Result.error("便签内容不能为空");
            }
            
            NoteDTO result = notesService.updateNote(id, noteDTO, userId);
            if (result == null) {
                return Result.error("便签不存在或无权修改");
            }
            return Result.success(result);
        } catch (Exception e) {
            log.error("更新便签失败", e);
            return Result.error("更新便签失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除便签", description = "删除指定的便签")
    public Result<Void> deleteNote(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("删除便签，便签ID: {}, 用户ID: {}", id, userId);
            
            boolean success = notesService.deleteNote(id, userId);
            return success ? Result.success() : Result.error("删除失败，便签不存在或无权删除");
        } catch (Exception e) {
            log.error("删除便签失败", e);
            return Result.error("删除便签失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除便签", description = "批量删除多个便签")
    public Result<String> batchDeleteNotes(@RequestBody List<Long> ids, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("批量删除便签，便签IDs: {}, 用户ID: {}", ids, userId);
            
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的便签");
            }
            
            int deletedCount = notesService.batchDeleteNotes(ids, userId);
            return Result.success("成功删除 " + deletedCount + " 条便签");
        } catch (Exception e) {
            log.error("批量删除便签失败", e);
            return Result.error("批量删除便签失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/pin")
    @Operation(summary = "切换置顶状态", description = "设置或取消便签置顶")
    public Result<Void> togglePin(@PathVariable Long id, 
                                 @RequestParam Boolean isPinned,
                                 HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("切换便签置顶状态，便签ID: {}, 用户ID: {}, 置顶状态: {}", id, userId, isPinned);
            
            boolean success = notesService.togglePin(id, isPinned, userId);
            return success ? Result.success() : Result.error("操作失败，便签不存在或无权修改");
        } catch (Exception e) {
            log.error("切换置顶状态失败", e);
            return Result.error("切换置顶状态失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新便签状态", description = "更新便签的状态")
    public Result<Void> updateStatus(@PathVariable Long id, 
                                    @RequestParam String status,
                                    HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("更新便签状态，便签ID: {}, 用户ID: {}, 状态: {}", id, userId, status);
            
            // 验证状态值
            if (!isValidStatus(status)) {
                return Result.error("无效的状态值");
            }
            
            boolean success = notesService.updateNoteStatus(id, status, userId);
            return success ? Result.success() : Result.error("操作失败，便签不存在或无权修改");
        } catch (Exception e) {
            log.error("更新便签状态失败", e);
            return Result.error("更新便签状态失败：" + e.getMessage());
        }
    }

    /**
     * 验证状态值是否有效
     */
    private boolean isValidStatus(String status) {
        return "active".equals(status) || "completed".equals(status) || "archived".equals(status);
    }

    @PutMapping("/{id}/complete")
    @Operation(summary = "标记便签为已完成", description = "将便签状态设置为已完成")
    public Result<Void> markCompleted(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("标记便签为已完成，便签ID: {}, 用户ID: {}", id, userId);
            
            boolean success = notesService.markNoteCompleted(id, userId);
            return success ? Result.success() : Result.error("操作失败，便签不存在或无权修改");
        } catch (Exception e) {
            log.error("标记便签完成失败", e);
            return Result.error("标记便签完成失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "标记便签为活跃状态", description = "将便签状态设置为活跃")
    public Result<Void> markActive(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getCurrentUserId(request);
            log.info("标记便签为活跃状态，便签ID: {}, 用户ID: {}", id, userId);
            
            boolean success = notesService.markNoteActive(id, userId);
            return success ? Result.success() : Result.error("操作失败，便签不存在或无权修改");
        } catch (Exception e) {
            log.error("标记便签活跃失败", e);
            return Result.error("标记便签活跃失败：" + e.getMessage());
        }
    }
} 