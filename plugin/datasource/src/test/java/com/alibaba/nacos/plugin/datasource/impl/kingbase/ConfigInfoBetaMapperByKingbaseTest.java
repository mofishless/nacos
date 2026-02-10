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
import com.alibaba.nacos.plugin.datasource.constants.TableConstant;
import com.alibaba.nacos.plugin.datasource.model.MapperContext;
import com.alibaba.nacos.plugin.datasource.model.MapperResult;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigInfoBetaMapperByKingbaseTest {

    int startRow = 0;

    int pageSize = 5;

    String appName = "appName";

    String tenantId = "tenantId";

    String id = "123";

    List<Long> ids = Lists.newArrayList(1L, 2L, 3L, 5L, 144L);

    Timestamp startTime = new Timestamp(System.currentTimeMillis());

    Timestamp endTime = new Timestamp(System.currentTimeMillis());

    MapperContext context;

    private ConfigInfoBetaMapperByKingbase configInfoBetaMapperByKingbase;

    @BeforeEach
    void setUp() throws Exception {
        configInfoBetaMapperByKingbase = new ConfigInfoBetaMapperByKingbase();

        context = new MapperContext(startRow, pageSize);
        context.putWhereParameter(FieldConstant.APP_NAME, appName);
        context.putWhereParameter(FieldConstant.TENANT_ID, tenantId);
        context.putWhereParameter(FieldConstant.ID, id);
        context.putWhereParameter(FieldConstant.START_TIME, startTime);
        context.putWhereParameter(FieldConstant.END_TIME, endTime);
        context.putWhereParameter(FieldConstant.IDS, ids);

    }

    @Test
    void testFindAllConfigInfoBetaForDumpAllFetchRows() {
        MapperResult result = configInfoBetaMapperByKingbase.findAllConfigInfoBetaForDumpAllFetchRows(context);
        String sql = result.getSql();
        List<Object> paramList = result.getParamList();
        // KingBase 使用 LIMIT count OFFSET offset 语法
        assertEquals(sql, " SELECT t.id,data_id,group_id,tenant_id,app_name,content,md5,gmt_modified,beta_ips,encrypted_data_key "
                + " FROM ( SELECT id FROM config_info_beta  ORDER BY id LIMIT " + pageSize + " OFFSET " + startRow + " )"
                + "  g, config_info_beta t WHERE g.id = t.id ");
        assertEquals(paramList, Arrays.asList(pageSize, startRow));
    }

    @Test
    void testGetTableName() {
        String tableName = configInfoBetaMapperByKingbase.getTableName();
        assertEquals(TableConstant.CONFIG_INFO_BETA, tableName);
    }

    @Test
    void testGetDataSource() {
        String dataSource = configInfoBetaMapperByKingbase.getDataSource();
        assertEquals(DataSourceConstant.KINGBASE, dataSource);
    }
}
