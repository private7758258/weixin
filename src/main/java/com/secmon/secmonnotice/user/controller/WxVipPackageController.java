package com.secmon.secmonnotice.user.controller;

import com.secmon.secmonnotice.user.service.IWxVipPackageService;
import com.secmon.secmonnotice.user.entity.WxVipPackage;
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
* @since 2025-08-26
*/
@Api(tags = "会员套餐表管理")
@RestController
@RequestMapping("/user/vipPackage")
    public class WxVipPackageController {

    @Autowired
    private IWxVipPackageService iWxVipPackageService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增会员套餐表", notes = "添加一条新的会员套餐表记录")
    @PostMapping
    public Result save(@ApiParam(value = "会员套餐表实体对象", required = true)
                        @RequestBody WxVipPackage entity) {
        return Result.success(iWxVipPackageService.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改会员套餐表", notes = "根据ID更新会员套餐表信息")
    @PutMapping
    public Result update(@ApiParam(value = "会员套餐表实体对象（需包含ID）", required = true)
                            @RequestBody WxVipPackage entity) {
        return Result.success(iWxVipPackageService.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除会员套餐表", notes = "根据ID删除会员套餐表")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxVipPackageService.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条会员套餐表", notes = "根据ID查询会员套餐表详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxVipPackageService.getById(id));
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部会员套餐表", notes = "获取所有会员套餐表列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxVipPackageService.list());
    }
}

