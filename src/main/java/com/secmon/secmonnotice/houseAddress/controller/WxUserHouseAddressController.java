package com.secmon.secmonnotice.houseAddress.controller;

import com.secmon.secmonnotice.houseAddress.service.IWxUserHouseAddressService;
import com.secmon.secmonnotice.houseAddress.entity.WxUserHouseAddress;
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
* @since 2025-08-19
*/
@Api(tags = "用户房屋地址信息表（存储用户关联的小区住房详细信息）管理")
@RestController
@RequestMapping("/houseAddress/wxUserHouseAddress")
    public class WxUserHouseAddressController {

    @Autowired
    private IWxUserHouseAddressService iWxUserHouseAddressService;

    /**
    * 新增
    */
    @ApiOperation(value = "新增用户房屋地址信息表（存储用户关联的小区住房详细信息）", notes = "添加一条新的用户房屋地址信息表（存储用户关联的小区住房详细信息）记录")
    @PostMapping
    public Result save(@ApiParam(value = "用户房屋地址信息表（存储用户关联的小区住房详细信息）实体对象", required = true)
                        @RequestBody WxUserHouseAddress entity) {
        return Result.success(iWxUserHouseAddressService.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改用户房屋地址信息表（存储用户关联的小区住房详细信息）", notes = "根据ID更新用户房屋地址信息表（存储用户关联的小区住房详细信息）信息")
    @PutMapping
    public Result update(@ApiParam(value = "用户房屋地址信息表（存储用户关联的小区住房详细信息）实体对象（需包含ID）", required = true)
                            @RequestBody WxUserHouseAddress entity) {
        return Result.success(iWxUserHouseAddressService.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除用户房屋地址信息表（存储用户关联的小区住房详细信息）", notes = "根据ID删除用户房屋地址信息表（存储用户关联的小区住房详细信息）")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxUserHouseAddressService.removeById(id));
    }


    /**
     * 删除
     */
    @ApiOperation(value = "删除用户房屋地址信息表（存储用户关联的小区住房详细信息）", notes = "根据ID删除用户房屋地址信息表（存储用户关联的小区住房详细信息）")
    @GetMapping("/del/{id}")
    public Result delAddress(@ApiParam(value = "主键ID", required = true)
                         @PathVariable Long id) {
        return Result.success(iWxUserHouseAddressService.delById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条用户房屋地址信息表（存储用户关联的小区住房详细信息）", notes = "根据ID查询用户房屋地址信息表（存储用户关联的小区住房详细信息）详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(iWxUserHouseAddressService.getById(id));
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部用户房屋地址信息表（存储用户关联的小区住房详细信息）", notes = "获取所有用户房屋地址信息表（存储用户关联的小区住房详细信息）列表")
    @GetMapping
    public Result list() {
        return Result.success(iWxUserHouseAddressService.list());
    }


    /**
     * 查询最新一条小区信息
     */
    @ApiOperation(value = "查询最新一条小区信息", notes = "查询最新一条小区信息")
    @GetMapping("getCommunityByOne")
    public Result getCommunityByOne() {
        return Result.success(iWxUserHouseAddressService.getCommunityByOne());
    }
}

