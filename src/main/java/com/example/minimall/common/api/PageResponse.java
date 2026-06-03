package com.example.minimall.common.api;

import java.util.List;

/**
 * 分页返回模型。暂时没有实际分页返回实现
 */
public record PageResponse<T>(List<T> records, long total, long pageNo, long pageSize) {
}
