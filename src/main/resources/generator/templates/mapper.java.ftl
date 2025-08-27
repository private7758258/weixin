package ${package.Mapper};

import ${package.Entity}.${entity};
import java.util.List;

/**
* @author ${author}
* @since ${date}
*/
<#if kotlin>
    interface ${table.mapperName} : ${superMapperClass}<${entity}> {
    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    fun insert(entity: ${entity}): Int

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    fun updateById(entity: ${entity}): Int

    /**
    * 根据ID删除
    * @param id 主键ID
    * @return 影响行数
    */
    fun deleteById(id: Long): Int

    /**
    * 根据ID查询
    * @param id 主键ID
    * @return 实体对象
    */
    fun selectById(id: Long): ${entity}?

    /**
    * 查询所有记录
    * @return 实体列表
    */
    fun selectList(): List<${entity}>
    }
<#else>
public interface ${table.mapperName}  {

    /**
    * 新增记录
    * @param entity 实体对象
    * @return 影响行数
    */
    int insert(${entity} entity);

    /**
    * 根据ID更新
    * @param entity 实体对象（含ID）
    * @return 影响行数
    */
    int updateById(${entity} entity);

    /**
    * 根据ID删除
    * @param id 主键ID
    * @return 影响行数
    */
    int deleteById(Long id);

    /**
    * 根据ID查询
    * @param id 主键ID
    * @return 实体对象
    */
    ${entity} selectById(Long id);

    /**
    * 查询所有记录
    * @return 实体列表
    */
    List<${entity}> selectList();
}
</#if>

