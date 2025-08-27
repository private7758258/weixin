package ${package.Service};

import ${package.Entity}.${entity};
import java.util.List;

/**
* @author ${author}
* @since ${date}
*/
<#if kotlin>
    interface ${table.serviceName} : ${superServiceClass}<${entity}> {
    // 新增
    fun save(entity: ${entity}): Boolean

    // 修改
    fun updateById(entity: ${entity}): Boolean

    // 删除
    fun removeById(id: Long): Boolean

    // 单条查询
    fun getById(id: Long): ${entity}?

    // 全部查询
    fun list(): List<${entity}>
    }
<#else>
public interface ${table.serviceName}  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 是否成功
    */
    boolean save(${entity} entity);

    /**
    * 根据ID修改
    * @param entity 实体对象（含ID）
    * @return 是否成功
    */
    boolean updateById(${entity} entity);

    /**
    * 根据ID删除
    * @param id 主键ID
    * @return 是否成功
    */
    boolean removeById(Long id);

    /**
    * 根据ID查询
    * @param id 主键ID
    * @return 实体对象
    */
    ${entity} getById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<${entity}> list();
}
</#if>

