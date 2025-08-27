package com.secmon.secmonnotice.log.controller;

import com.secmon.secmonnotice.log.service.IWxOperationLogService;
import com.secmon.secmonnotice.log.entity.WxOperationLog;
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
* @since 2025-08-09
*/
@Api(tags = "用户操作日志表管理")
@RestController
@RequestMapping("/log/wx-operation-log")
    public class WxOperationLogController {

    @Autowired
    private IWxOperationLogService iWxOperationLogService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增用户操作日志表", notes = "添加一条新的用户操作日志表记录")
    @PostMapping
    public Result save(@ApiParam(value = "用户操作日志表实体对象", required = true)
                        @RequestBody WxOperationLog entity) {
        return Result.success(iWxOperationLogService.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改用户操作日志表", notes = "根据ID更新用户操作日志表信息")
    @PutMapping
    public Result update(@ApiParam(value = "用户操作日志表实体对象（需包含ID）", required = true)
                            @RequestBody WxOperationLog entity) {
        return Result.success(iWxOperationLogService.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除用户操作日志表", notes = "根据ID删除用户操作日志表")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxOperationLogService.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条用户操作日志表", notes = "根据ID查询用户操作日志表详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxOperationLogService.getById(id));
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部用户操作日志表", notes = "获取所有用户操作日志表列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxOperationLogService.list());
    }
}

