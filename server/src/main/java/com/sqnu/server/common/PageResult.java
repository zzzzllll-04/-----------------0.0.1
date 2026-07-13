package com.sqnu.server.common;

import org.springframework.data.domain.Page;

import java.util.Collections;
import java.util.List;

/**
 * 分页查询结果封装
 *
 * @param <T> 数据类型
 * @author 商丘市智能农田管理系统
 */
public class PageResult<T> {

    /** 当前页数据列表 */
    private List<T> records;

    /** 总记录数 */
    private long total;

    /** 当前页码 */
    private int page;

    /** 每页记录数 */
    private int size;

    /** 总页数 */
    private int pages;

    /**
     * 从 Spring Data Page 对象转换
     *
     * @param page Spring Data 分页对象
     * @param <T>  数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(Page<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(page.getContent());
        result.setTotal(page.getTotalElements());
        result.setPage(page.getNumber() + 1);
        result.setSize(page.getSize());
        result.setPages(page.getTotalPages());
        return result;
    }

    /**
     * 从 MyBatis-Plus Page 对象转换
     *
     * @param records  数据列表
     * @param total    总记录数
     * @param pageNum  当前页码
     * @param pageSize 每页记录数
     * @param <T>      数据类型
     * @return 分页结果
     */
    public static <T> PageResult<T> of(List<T> records, long total, int pageNum, int pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(total);
        result.setPage(pageNum);
        result.setSize(pageSize);
        result.setPages((int) Math.ceil((double) total / pageSize));
        return result;
    }

    /**
     * 空分页结果
     */
    public static <T> PageResult<T> empty() {
        PageResult<T> result = new PageResult<>();
        result.setRecords(Collections.emptyList());
        result.setTotal(0);
        result.setPage(1);
        result.setSize(0);
        result.setPages(0);
        return result;
    }

    // ==================== Getter/Setter ====================

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getPages() {
        return pages;
    }

    public void setPages(int pages) {
        this.pages = pages;
    }
}
