package com.blog.xlog.common;

import lombok.Data;

@Data
public class PageResult<T> {
    private Long total;
    private Integer pageNum;
    private Integer pageSize;
    private T list;

    public PageResult() {}

    public PageResult(Long total, Integer pageNum, Integer pageSize, T list) {
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.list = list;
    }
}
