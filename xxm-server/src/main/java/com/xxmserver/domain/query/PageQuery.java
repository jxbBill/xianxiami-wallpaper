package com.xxmserver.domain.query;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.io.Serializable;

@Data
public class PageQuery implements Serializable {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String sortBy;
    private Boolean isAsc;


    // 封装分页条件
    public <T> Page<T> toMpPage(OrderItem... orders) {
        // 1.分页条件
        Page<T> p = Page.of(pageNum, pageSize);
        // 2.排序条件
        // 2.1.先看前端有没有传排序字段
        if (sortBy != null) {
            if (Boolean.TRUE.equals(isAsc)) {
                p.addOrder(OrderItem.asc(sortBy));
            } else {
                p.addOrder(OrderItem.desc(sortBy));
            }
            return p;
        }

        // 2.2.再看有没有手动指定排序字段
        if (orders != null) {
            p.addOrder(orders);
        }

        //2.3 如果不添加任何排序条件，那么最终的分页对象 Page<T> 不会添加任何排序条件。
        return p;
    }

    // 默认按照指定字段排序
    public <T> Page<T> toMpPage(String defaultSortBy, boolean isAsc) {
        return this.toMpPage(isAsc ? OrderItem.asc(defaultSortBy) : OrderItem.desc(defaultSortBy));
    }

    //默认按照创建时间降序
    public <T> Page<T> toMpPageDefaultSortByCreateTimeDesc() {
        return toMpPage("create_time", true);
    }

    //默认按照更新时间降序
    public <T> Page<T> toMpPageDefaultSortByUpdateTimeDesc() {
        return toMpPage("update_time", false);
    }
}
