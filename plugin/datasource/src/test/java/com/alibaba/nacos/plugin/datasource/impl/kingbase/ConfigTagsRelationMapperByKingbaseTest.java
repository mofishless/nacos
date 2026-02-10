/*
 * Copyright 1999-2022 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.nacos.plugin.datasource.impl.kingbase;

import com.alibaba.nacos.plugin.datasource.constants.DataSourceConstant;
import com.alibaba.nacos.plugin.datasource.constants.FieldConstant;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigTagsRelationMapperByKingbaseTest {

    int startRow = 0;

    int pageSize = 5;

    String appName = "appName";

    String tenantId = "tenantId";

    String dataId = "dataId";

    String groupId = "groupId";

    String content = "key=value";

    String[] tagArr = new String[] {"tag1", "tag2"};

    String[] types = new String[] {"properties", "yaml"};

    MapperContext context;

    private ConfigTagsRelationMapperByKingbase configTagsRelationMapperByKingbase;

    @BeforeEach
    void setUp() throws Exception {
        configTagsRelationMapperByKingbase = new ConfigTagsRelationMapperByKingbase();
        context = new MapperContext(startRow, pageSize);
        context.putWhereParameter(FieldConstant.TENANT_ID, tenantId);
        context.putWhereParameter(FieldConstant.DATA_ID, dataId);
        context.putWhereParameter(FieldConstant.GROUP_ID, groupId);
        context.putWhereParameter(FieldConstant.APP_NAME, appName);
        context.putWhereParameter(FieldConstant.CONTENT, content);
        context.putWhereParameter(FieldConstant.TAG_ARR, tagArr);
        context.putWhereParameter(FieldConstant.TYPE, types);
    }

    @Test
    void testFindConfigInfo4PageFetchRows() {
        MapperResult mapperResult = configTagsRelationMapperByKingbase.findConfigInfo4PageFetchRows(context);
        String sql = mapperResult.getSql();
        List<Object> paramList = mapperResult.getParamList();

        // KingBase 使用 STRING_AGG 替代 GROUP_CONCAT
        assertEquals(true, sql.contains("STRING_AGG(DISTINCT d.tag_name, ',') as config_tags"));
        assertEquals(true, sql.contains("LEFT JOIN config_tags_relation d ON c.id=d.id"));
        assertEquals(true, sql.contains("GROUP BY"));
        assertEquals(true, sql.contains("FROM (SELECT"));
        assertEquals(true, sql.contains("LIMIT " + pageSize + " OFFSET " + startRow));

        // 验证参数数量 (tenant + dataId + group + appName + content + 2个tag)
        assertEquals(6, paramList.size());
        assertEquals(tenantId, paramList.get(0));
        assertEquals(dataId, paramList.get(1));
        assertEquals(groupId, paramList.get(2));
        assertEquals(appName, paramList.get(3));
        assertEquals(content, paramList.get(4));
        assertEquals(tagArr[0], paramList.get(5));
    }

    @Test
    void testFindConfigInfoLike4PageFetchRows() {
        MapperResult mapperResult = configTagsRelationMapperByKingbase.findConfigInfoLike4PageFetchRows(context);
        String sql = mapperResult.getSql();
        List<Object> paramList = mapperResult.getParamList();

        // KingBase 使用 STRING_AGG 替代 GROUP_CONCAT
        assertEquals(true, sql.contains("STRING_AGG(DISTINCT d.tag_name, ',') as config_tags"));
        assertEquals(true, sql.contains("LEFT JOIN config_tags_relation d ON c.id=d.id"));
        assertEquals(true, sql.contains("GROUP BY"));
        assertEquals(true, sql.contains("LIKE"));
        assertEquals(true, sql.contains("IN"));
        assertEquals(true, sql.contains("FROM (SELECT"));
        assertEquals(true, sql.contains("LIMIT " + pageSize + " OFFSET " + startRow));

        // 验证参数数量 (tenant + dataId + group + appName + content + 2个tag + 2个type)
        assertEquals(8, paramList.size());
    }

    @Test
    void testGetDataSource() {
        String dataSource = configTagsRelationMapperByKingbase.getDataSource();
        assertEquals(DataSourceConstant.KINGBASE, dataSource);
    }
}
