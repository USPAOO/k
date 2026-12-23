/*
 * 所属模块：公共分页
 * 文件职责：统一列表分页结果、总数与当前页信息。
 * 对应计划：plan.md 第6.2、8.4步。
 */
package com.example.backend.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 统一分页返回：当前页数据、总数、页码与每页条数。
 */
@Data
@AllArgsConstructor
public class PageResult<T> {

    /** 当前页数据 */
    private List<T> list;
    /** 符合条件的总条数 */
    private long total;
    /** 当前页码，从 1 开始 */
    private int page;
    /** 每页条数 */
    private int size;

    public static <T> PageResult<T> of(List<T> list, long total, int page, int size) {
        return new PageResult<>(list, total, page, size);
    }
}
