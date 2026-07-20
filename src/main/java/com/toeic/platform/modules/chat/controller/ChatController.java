package com.toeic.platform.modules.chat.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.modules.chat.dto.request.ChatConversationRequest;
import com.toeic.platform.modules.chat.dto.request.ChatGroupCreateRequest;
import com.toeic.platform.modules.chat.dto.request.ChatGroupMembersRequest;
import com.toeic.platform.modules.chat.dto.request.ChatGroupUpdateRequest;
import com.toeic.platform.modules.chat.dto.response.ChatConversationResponse;
import com.toeic.platform.modules.chat.dto.response.ChatImageUploadResponse;
import com.toeic.platform.modules.chat.dto.response.ChatMessageResponse;
import com.toeic.platform.modules.chat.dto.response.ChatStatusResponse;
import com.toeic.platform.modules.chat.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ChatImageUploadResponse>> uploadImage(
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.ok(ApiResponse.success("Upload thành công", chatService.uploadImage(file)));
    }

    @PostMapping("/conversations")
    public ResponseEntity<ApiResponse<ChatConversationResponse>> getOrCreateConversation(
            @Valid @RequestBody ChatConversationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                chatService.getOrCreateConversation(request.getParticipantUserId())
        ));
    }

    @PostMapping("/groups")
    public ResponseEntity<ApiResponse<ChatConversationResponse>> createGroup(
            @Valid @RequestBody ChatGroupCreateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.createGroup(request)));
    }

    @PutMapping("/groups/{conversationId}")
    public ResponseEntity<ApiResponse<ChatConversationResponse>> updateGroup(
            @PathVariable Long conversationId,
            @Valid @RequestBody ChatGroupUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.updateGroup(conversationId, request)));
    }

    @PostMapping("/groups/{conversationId}/members")
    public ResponseEntity<ApiResponse<ChatConversationResponse>> addGroupMembers(
            @PathVariable Long conversationId,
            @Valid @RequestBody ChatGroupMembersRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.addGroupMembers(conversationId, request)));
    }

    @DeleteMapping("/groups/{conversationId}/members/{memberUserId}")
    public ResponseEntity<ApiResponse<ChatConversationResponse>> removeGroupMember(
            @PathVariable Long conversationId,
            @PathVariable Integer memberUserId
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.removeGroupMember(conversationId, memberUserId)));
    }

    @DeleteMapping("/groups/{conversationId}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveGroup(@PathVariable Long conversationId) {
        chatService.leaveGroup(conversationId);
        return ResponseEntity.ok(ApiResponse.successMessage("Rời nhóm thành công."));
    }

    @DeleteMapping("/groups/{conversationId}")
    public ResponseEntity<ApiResponse<Void>> deleteGroup(@PathVariable Long conversationId) {
        chatService.deleteGroup(conversationId);
        return ResponseEntity.ok(ApiResponse.successMessage("Xóa nhóm thành công."));
    }

    @GetMapping("/conversations")
    public ResponseEntity<ApiResponse<PageResponse<ChatConversationResponse>>> getMyConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getMyConversations(page, size)));
    }

    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<ApiResponse<ChatConversationResponse>> getConversationDetail(@PathVariable Long conversationId) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getConversationDetail(conversationId)));
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<ApiResponse<PageResponse<ChatMessageResponse>>> getConversationMessages(
            @PathVariable Long conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                chatService.getConversationMessages(conversationId, page, size)
        ));
    }

    @PatchMapping("/conversations/{conversationId}/read")
    public ResponseEntity<ApiResponse<ChatStatusResponse>> markConversationAsRead(@PathVariable Long conversationId) {
        return ResponseEntity.ok(ApiResponse.success(chatService.markConversationAsRead(conversationId)));
    }
}
