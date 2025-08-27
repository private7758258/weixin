<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="${package.Mapper}.${table.mapperName}">

    <!-- 基础字段列表（确保 table.fields 是列表） -->
    <sql id="Base_Column_List">
        <#-- 检查 table.fields 是否是列表，否则报错提示 -->
        <#if table.fields?? && table.fields?is_sequence>
            <#list table.fields as field>${field.name}<#if field_has_next>, </#if></#list>
        <#else>
        <#-- 如果 table.fields 不是列表，抛出明确错误 -->
            ${"ERROR: table.fields is not a sequence! Check your data model."}
        </#if>
    </sql>

    <!-- 新增记录（静态写法，避免动态问题） -->
    <insert id="insert" parameterType="${package.Entity}.${entity}"
            useGeneratedKeys="true"  keyProperty="id" keyColumn="id" >
        INSERT INTO ${table.name}
        <trim prefix="(" suffix=")" suffixOverrides=",">
            <#if table.fields?? && table.fields?is_sequence>
                <#list table.fields as field>
                    <#if !field.keyFlag> ${field.name}<#if field_has_next>, </#if>
                    </#if>
                </#list>
            </#if>
        </trim>
        <trim prefix="VALUES (" suffix=")" suffixOverrides=",">
            <#if table.fields?? && table.fields?is_sequence>
                <#list table.fields as field>
                    <#if !field.keyFlag><#noparse>#{</#noparse>${field.propertyName}<#noparse>}</#noparse><#if field_has_next>, </#if>
                    </#if>
                </#list>
            </#if>
        </trim>
    </insert>

    <!-- 更新记录（动态排除 null 字段） -->
    <update id="updateById" parameterType="${package.Entity}.${entity}">
        UPDATE ${table.name}
        <set>
            <#if table.fields?? && table.fields?is_sequence>
                <#list table.fields as field>
                    <#if !field.keyFlag>
            <if test="${field.propertyName} != null">
                ${field.name} =  <#noparse>#{</#noparse>${field.propertyName}<#noparse>}</#noparse>,
            </if>
                    </#if>
                </#list>
            </#if>
        </set>
        WHERE id = <#noparse>#{id}</#noparse>
    </update>

    <!-- 查询单条记录 -->
    <select id="selectById" resultType="${package.Entity}.${entity}">
        SELECT <include refid="Base_Column_List" />
        FROM ${table.name}
        WHERE id =  <#noparse>#{id}</#noparse>
    </select>

    <!-- deleteById 方法（根据主键删除） -->
    <delete id="deleteById" parameterType="java.lang.Long">
        DELETE FROM  ${table.name}
        WHERE id = <#noparse>#{id}</#noparse>
    </delete>

    <!-- 查询列表（动态条件） -->
    <select id="selectList" resultType="${package.Entity}.${entity}">
        SELECT <include refid="Base_Column_List" />
        FROM ${table.name}
        <where>
            <#if table.fields?? && table.fields?is_sequence>
                <#list table.fields as field>
                    <#if !field.keyFlag>
            <if test="param.${field.propertyName} != null">
                AND ${field.name} = <#noparse>#{</#noparse>${field.propertyName}<#noparse>}</#noparse>
            </if>
                    </#if>
                </#list>
            </#if>
        </where>
    </select>
</mapper>
