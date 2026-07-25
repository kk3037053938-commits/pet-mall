package com.petmall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petmall.common.BizException;
import com.petmall.common.Result;
import com.petmall.entity.Banner;
import com.petmall.entity.Notice;
import com.petmall.mapper.BannerMapper;
import com.petmall.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端内容运营：轮播图 + 公告
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminContentController {

    private final BannerMapper bannerMapper;
    private final NoticeMapper noticeMapper;

    // ---------- 轮播图 ----------
    @GetMapping("/banner/list")
    public Result<List<Banner>> bannerList() {
        return Result.success(bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort)));
    }

    @PostMapping("/banner")
    public Result<Void> bannerAdd(@RequestBody Banner banner) {
        if (banner.getImage() == null || banner.getImage().isBlank()) {
            throw new BizException("请上传轮播图");
        }
        banner.setId(null);
        banner.setStatus(banner.getStatus() == null ? 1 : banner.getStatus());
        bannerMapper.insert(banner);
        return Result.success();
    }

    @PutMapping("/banner/{id}")
    public Result<Void> bannerUpdate(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        bannerMapper.updateById(banner);
        return Result.success();
    }

    @DeleteMapping("/banner/{id}")
    public Result<Void> bannerDelete(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.success();
    }

    // ---------- 公告 ----------
    @GetMapping("/notice/list")
    public Result<List<Notice>> noticeList() {
        return Result.success(noticeMapper.selectList(
                new LambdaQueryWrapper<Notice>().orderByDesc(Notice::getCreateTime)));
    }

    @PostMapping("/notice")
    public Result<Void> noticeAdd(@RequestBody Notice notice) {
        if (notice.getTitle() == null || notice.getTitle().isBlank()) {
            throw new BizException("公告标题不能为空");
        }
        notice.setId(null);
        notice.setStatus(notice.getStatus() == null ? 1 : notice.getStatus());
        noticeMapper.insert(notice);
        return Result.success();
    }

    @PutMapping("/notice/{id}")
    public Result<Void> noticeUpdate(@PathVariable Long id, @RequestBody Notice notice) {
        notice.setId(id);
        noticeMapper.updateById(notice);
        return Result.success();
    }

    @DeleteMapping("/notice/{id}")
    public Result<Void> noticeDelete(@PathVariable Long id) {
        noticeMapper.deleteById(id);
        return Result.success();
    }
}
