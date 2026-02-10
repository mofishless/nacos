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
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigInfoGrayMapperByKingbaseTest {

    private ConfigInfoGrayMapperByKingbase configInfoGrayMapperByKingbase;

    @Test
    void testFindAllConfigInfoGrayForDumpAllFetchRows() {
        configInfoGrayMapperByKingbase = new ConfigInfoGrayMapperByKingbase();
        int startRow = 0;
        int pageSize = 5;
        // KingBase 使用 LIMIT count OFFSET offset 语法
        String expectedSql = " SELECT id,data_id,group_id,tenant_id,gray_name,gray_rule,app_name,content,md5,gmt_modified "
                + " FROM  config_info_gray  ORDER BY id LIMIT " + pageSize + " OFFSET " + startRow;
        assertEquals(expectedSql, configInfoGrayMapperByKingbase.findAllConfigInfoGrayForDumpAllFetchRows(null).getSql());
    }

    @Test
    void testGetDataSource() {
        configInfoGrayMapperByKingbase = new ConfigInfoGrayMapperByKingbase();
        assertEquals(DataSourceConstant.KINGBASE, configInfoGrayMapperByKingbase.getDataSource());
    }
}
