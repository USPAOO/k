/*
 * 所属模块：房间与成员 F05
 * 文件职责：房间详情、成员列表、本人房间和移除受邀成员。
 * 对应计划：plan.md 第9—10步。
 * 编写说明：只处理HTTP输入输出，具体业务交给service，不在控制器重复实现权限规则。
 */
package com.example.backend.controller;

import com.example.backend.common.ApiResponse;
import com.example.backend.dto.response.RoomDetailResponse;
import com.example.backend.service.RoomService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /** 本人可进入的房间列表。 */
    @GetMapping("/mine")
    public ApiResponse<List<RoomDetailResponse>> mine() {
        return ApiResponse.success(roomService.myRooms());
    }

    /** 房间详情（仅活跃成员或管理员可见）。 */
    @GetMapping("/{id}")
    public ApiResponse<RoomDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.success(roomService.detail(id));
    }
}
