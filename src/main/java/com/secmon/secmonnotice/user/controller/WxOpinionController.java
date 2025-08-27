package com.secmon.secmonnotice.user.controller;

import com.secmon.secmonnotice.user.service.IWxOpinionService;
import com.secmon.secmonnotice.user.entity.WxOpinion;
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
@Api(tags = "意见箱管理")
@RestController
@RequestMapping("/user/wxOpinion")
    public class WxOpinionController {

    @Autowired
    private IWxOpinionService iWxOpinionService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增意见箱", notes = "添加一条新的意见箱记录")
    @PostMapping
    public Result save(@ApiParam(value = "意见箱实体对象", required = true)
                        @RequestBody WxOpinion entity) {
        return Result.success(iWxOpinionService.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改意见箱", notes = "根据ID更新意见箱信息")
    @PutMapping
    public Result update(@ApiParam(value = "意见箱实体对象（需包含ID）", required = true)
                            @RequestBody WxOpinion entity) {
        return Result.success(iWxOpinionService.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除意见箱", notes = "根据ID删除意见箱")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxOpinionService.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条意见箱", notes = "根据ID查询意见箱详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxOpinionService.getById(id));
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部意见箱", notes = "获取所有意见箱列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxOpinionService.list());
    }
}

