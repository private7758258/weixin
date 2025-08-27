package ${package.Controller};

import ${package.Service}.${table.serviceName};
import ${package.Entity}.${table.entityName};
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.secmon.secmonnotice.common.Result;
import java.util.List;

<#if restControllerStyle>
    import org.springframework.web.bind.annotation.RestController;
<#else>
    import org.springframework.stereotype.Controller;
</#if>
<#if superControllerClassPackage??>
    import ${superControllerClassPackage};
</#if>

/**
* @author ${author}
* @since ${date}
*/
@Api(tags = "${table.comment!''}管理")
<#if restControllerStyle>
@RestController
<#else>
@Controller
</#if>
@RequestMapping("<#if package.ModuleName??>/${package.ModuleName}</#if>/<#if controllerMappingHyphenStyle??>${controllerMappingHyphen}<#else>${table.entityPath}</#if>")
<#if kotlin>
    class ${table.controllerName}<#if superControllerClass??> : ${superControllerClass}()</#if>
<#else>
    <#if superControllerClass??>
public class ${table.controllerName} extends ${superControllerClass} {
    <#else>
    public class ${table.controllerName} {
    </#if>

    @Autowired
    private ${table.serviceName} ${table.serviceName?uncap_first};

    /**
    * 新增
    */
    @ApiOperation(value = "新增${table.comment!''}", notes = "添加一条新的${table.comment!''}记录")
    @PostMapping
    public Result save(@ApiParam(value = "${table.comment!''}实体对象", required = true)
                        @RequestBody ${table.entityName} entity) {
        return Result.success(${table.serviceName?uncap_first}.save(entity));
    }

    /**
    * 修改
    */
    @ApiOperation(value = "修改${table.comment!''}", notes = "根据ID更新${table.comment!''}信息")
    @PutMapping
    public Result update(@ApiParam(value = "${table.comment!''}实体对象（需包含ID）", required = true)
                            @RequestBody ${table.entityName} entity) {
        return Result.success(${table.serviceName?uncap_first}.updateById(entity));
    }

    /**
    * 删除
    */
    @ApiOperation(value = "删除${table.comment!''}", notes = "根据ID删除${table.comment!''}")
    @DeleteMapping("/{id}")
    public Result delete(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(${table.serviceName?uncap_first}.removeById(id));
    }

    /**
    * 单条查询
    */
    @ApiOperation(value = "查询单条${table.comment!''}", notes = "根据ID查询${table.comment!''}详情")
    @GetMapping("/{id}")
    public Result getById(@ApiParam(value = "主键ID", required = true)
                            @PathVariable Long id) {
        return Result.success(${table.serviceName?uncap_first}.getById(id));
    }

    /**
    * 全部查询
    */
    @ApiOperation(value = "查询全部${table.comment!''}", notes = "获取所有${table.comment!''}列表")
    @GetMapping
    public Result list() {
        return Result.success(${table.serviceName?uncap_first}.list());
    }
}
</#if>

