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
import com.alibaba.nacos.plugin.datasource.constants.TableConstant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigInfoTagMapperByKingbaseTest {

    private ConfigInfoTagMapperByKingbase configInfoTagMapperByKingbase;

    @Test
    void testFindAllConfigInfoTagForDumpAllFetchRows() {
        configInfoTagMapperByKingbase = new ConfigInfoTagMapperByKingbase();
        int startRow = 0;
        int pageSize = 5;
        // KingBase 使用 LIMIT count OFFSET offset 语法
        String expectedSql = " SELECT t.id,data_id,group_id,tenant_id,tag_id,app_name,content,md5,gmt_modified "
                + " FROM (  SELECT id FROM config_info_tag  ORDER BY id LIMIT " + pageSize + " OFFSET " + startRow + " ) "
                + "g, config_info_tag t  WHERE g.id = t.id  ";
        assertEquals(expectedSql, configInfoTagMapperByKingbase.findAllConfigInfoTagForDumpAllFetchRows(null).getSql());
    }

    @Test
    void testGetTableName() {
        configInfoTagMapperByKingbase = new ConfigInfoTagMapperByKingbase();
        assertEquals(TableConstant.CONFIG_INFO_TAG, configInfoTagMapperByKingbase.getTableName());
    }

    @Test
    void testGetDataSource() {
        configInfoTagMapperByKingbase = new ConfigInfoTagMapperByKingbase();
        assertEquals(DataSourceConstant.KINGBASE, configInfoTagMapperByKingbase.getDataSource());
    }
}
