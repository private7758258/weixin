package com.secmon.secmonnotice.notice.controller;

import com.secmon.secmonnotice.notice.service.IWxPageNoticeService;
import com.secmon.secmonnotice.notice.entity.WxPageNotice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.secmon.secmonnotice.common.Result;
import java.util.List;

    import org.springframework.web.bind.annotation.RestController;

/**
* @author
* @since 2025-08-21
*/
@Api(tags = "管理")
@RestController
@RequestMapping("/notice/pageNotice")
    public class WxPageNoticeController {

    @Autowired
    private IWxPageNoticeService iWxPageNoticeService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增", notes = "添加一条新的记录")
    @PostMapping
    public Result save(@ApiParam(value = "实体对象", required = true)
                        @RequestBody WxPageNotice entity) {
        return Result.success(iWxPageNoticeService.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改", notes = "根据ID更新信息")
    @PutMapping
    public Result update(@ApiParam(value = "实体对象（需包含ID）", required = true)
                            @RequestBody WxPageNotice entity) {
        return Result.success(iWxPageNoticeService.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除", notes = "根据ID删除")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxPageNoticeService.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条", notes = "根据ID查询详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxPageNoticeService.getById(id));
    }

    /**
     * 查询单个
     */
    @ApiOperation(value = "查询单个", notes = "查询单个")
    @GetMapping("/getByOne")
    public Result getByOne() {
        return Result.success(iWxPageNoticeService.getByOne());
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部", notes = "获取所有列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxPageNoticeService.list());
    }
}

