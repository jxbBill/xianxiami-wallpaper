package com.xxmserver.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xxmserver.common.api.Result;
import com.xxmserver.domain.dto.NoticeDTO;
import com.xxmserver.domain.dto.PageDTO;
import com.xxmserver.domain.pojo.Notice;
import com.xxmserver.domain.query.NoticeQuery;
import com.xxmserver.domain.vo.NoticeBackendVO;
import com.xxmserver.domain.vo.NoticeDetailVO;
import com.xxmserver.domain.vo.NoticeListVO;
import com.xxmserver.mapper.NoticeMapper;
import com.xxmserver.service.NoticeService;
import com.xxmserver.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 前台获取壁纸公告列表
     *
     * @param noticeQuery
     * @return
     */
    @Override
    @Cacheable(cacheNames = "notice", key = "'wallNews'")
    public Result getWallNewsList(NoticeQuery noticeQuery) {
        // 获取当前页码和每页记录数
        int pageNum = noticeQuery.getPageNum();
        int pageSize = noticeQuery.getPageSize();

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 使用 MyBatis-Plus 的 Wrapper 构建查询条件
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        // 添加查询条件
        if (noticeQuery.getSelect() != null) {
            queryWrapper.eq(Notice::getIsRecommended, noticeQuery.getSelect());
        }

        // 手动模拟分页查询
        List<Notice> notices = noticeMapper.selectList(queryWrapper)
                .stream()
                .skip(offset)
                .limit(pageSize)
                .toList();

        // 创建 VO 对象
        List<NoticeListVO> noticeList = notices.stream().map(notice -> {
            NoticeListVO vo = new NoticeListVO();
            BeanUtil.copyProperties(notice, vo);
            vo.set_id(notice.getId());
            vo.setSelect(notice.getIsRecommended());
            return vo;
        }).toList();

        return Result.success(noticeList);
    }

    /**
     * 前台获取壁纸公告详情
     *
     * @param id
     * @return
     */
    @Override
    @Cacheable(cacheNames = "notice", key = "'wallNewsDetail:' + #id")
    public Result getWallNewsDetail(String id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice != null) {
            NoticeDetailVO vo = new NoticeDetailVO();
            BeanUtil.copyProperties(notice, vo);
            vo.set_id(notice.getId());
            vo.setSelect(notice.getIsRecommended());
            return Result.success(vo);
        }
        return Result.error("未找到该公告");
    }


    /**
     * 后台获取所有公告
     *
     * @param noticeQuery
     * @return
     */
    @Override
    public Result getNoticeList(NoticeQuery noticeQuery) {
        //1.创建分页对象
        Page<Notice> page = noticeQuery.toMpPage();

        //2.分页查询
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        if (!StringUtils.isEmpty(noticeQuery.getTitle())){
            queryWrapper.like(Notice::getTitle, noticeQuery.getTitle());
        }
        if (!StringUtils.isEmpty(noticeQuery.getAuthor())){
            queryWrapper.like(Notice::getAuthor, noticeQuery.getAuthor());
        }

        Page<Notice> resultPage = noticeMapper.selectPage(page, queryWrapper);

        //3.封装VO结果——无需封装
        PageDTO<NoticeBackendVO> dto = PageDTO.of(resultPage, notice -> {
            NoticeBackendVO noticeBackendVO = new NoticeBackendVO();
            BeanUtil.copyProperties(notice, noticeBackendVO);
            return noticeBackendVO;
        });

        return Result.success(dto);
    }

    /**
     * 后台添加公告
     *
     * @param noticeDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "notice", allEntries = true)
    public Result addNotice(NoticeDTO noticeDTO) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以添加公告");
        }
        Notice notice = new Notice();
        BeanUtil.copyProperties(noticeDTO, notice, "articleStatus");
        notice.setPublishDate(System.currentTimeMillis());
        notice.setArticleStatus(noticeDTO.getArticleStatus().equals("published") ? 1 : 0);

        //获取当前发布者
        Map<String, Object> claims = ThreadLocalUtil.get();
        notice.setAuthor((String) claims.get("username"));

        int insert = noticeMapper.insert(notice);
        if (insert > 0) {
            return Result.success("添加成功");
        }
        return Result.error("添加失败");
    }

    /**
     * 后台修改公告
     *
     * @param noticeDTO
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "notice", key = "'wallNewsDetail:' + #noticeDTO.id")
    public Result updateNotice(NoticeDTO noticeDTO) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以修改公告");
        }
        // 获取公告
        Notice notice = noticeMapper.selectById(noticeDTO.getId());
        if (notice == null) {
            return Result.error("未找到该公告");
        }
        // 修改公告
        notice.setTitle(noticeDTO.getTitle());
        notice.setContent(noticeDTO.getContent());
        notice.setIsRecommended(noticeDTO.getIsRecommended());
        notice.setArticleStatus(noticeDTO.getArticleStatus().equals("published") ? 1 : 0);
        notice.setPublishDate(System.currentTimeMillis());
        //获取修改者
        Map<String, Object> claims = ThreadLocalUtil.get();
        notice.setAuthor((String) claims.get("username"));

        //修改
        int update = noticeMapper.updateById(notice);
        if (update > 0) {
            return Result.success("修改成功");
        }
        return Result.error("修改失败");
    }

    /**
     * 后台删除公告
     *
     * @param id
     * @return
     */
    @Override
    @CacheEvict(cacheNames = "notice", allEntries = true)
    public Result removeNoticeById(String id) {
        if (!isAdministrator()) {
            return Result.error("权限不足，只有管理员可以删除公告");
        }
        int delete = noticeMapper.deleteById(id);
        if (delete > 0) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }


    //判断当前后台用户的权限
    public boolean isAdministrator() {
        Map<String, Object> claims = ThreadLocalUtil.get();
        return (Boolean) claims.get("isAdministrator");
    }


}
