package ${package.ServiceImpl};

import ${package.Entity}.${entity};
import ${package.Mapper}.${table.mapperName};
import ${package.Service}.${table.serviceName};
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import com.secmon.secmonnotice.utils.login.UserContextUtil;
/**
* @author ${author}
* @since ${date}
*/
@Service
<#if kotlin>
open class ${table.serviceImplName} : ${superServiceImplClass}<${table.mapperName}, ${entity}>(), ${table.serviceName} {

  @Resource
  override lateinit var baseMapper: ${table.mapperName}

  /**
  * 新增记录
  */
  override fun save(entity: ${entity}): Boolean {
     return baseMapper.insert(entity) > 0
  }

  /**
  * 根据ID修改
  */
  override fun updateById(entity: ${entity}): Boolean {
     return baseMapper.updateById(entity) > 0
  }

  /**
  * 根据ID删除
  */
  override fun removeById(id: Long): Boolean {
     return baseMapper.deleteById(id) > 0
  }

  /**
  * 根据ID查询
  */
  override fun getById(id: Long): ${entity}? {
     return baseMapper.selectById(id)
  }

  /**
  * 查询所有记录
  */
  override fun list(): List<${entity}> {
     return baseMapper.selectList(null)
  }
 }
<#else>
public class ${table.serviceImplName}   implements ${table.serviceName}  {

   @Resource
   private ${table.mapperName} ${table.mapperName?uncap_first};

   /**
   * 新增记录
   *
   * @param entity 实体对象
   * @return 是否成功
   */
   @Override
   public boolean save(${entity} entity) {

      Long currentUserId = UserContextUtil.getCurrentUserId();
      return ${table.mapperName?uncap_first}.insert(entity) > 0;
   }

   /**
   * 根据ID修改
   *
   * @param entity 实体对象（含ID）
   * @return 是否成功
   */
   @Override
   public boolean updateById(${entity} entity) {
     return ${table.mapperName?uncap_first}.updateById(entity) > 0;
   }

   /**
   * 根据ID删除
   *
   * @param id 主键ID
   * @return 是否成功
   */
   @Override
   public boolean removeById(Long id) {
     return ${table.mapperName?uncap_first}.deleteById(id) > 0;
   }

   /**
   * 根据ID查询
   *
   * @param id 主键ID
   * @return 实体对象
   */
   @Override
   public ${entity} getById(Long id) {
     return ${table.mapperName?uncap_first}.selectById(id);
   }

   /**
   * 查询所有记录
   *
   * @return 实体列表
   */
   @Override
   public List<${entity}> list() {
     return ${table.mapperName?uncap_first}.selectList();
   }
 }
</#if>

