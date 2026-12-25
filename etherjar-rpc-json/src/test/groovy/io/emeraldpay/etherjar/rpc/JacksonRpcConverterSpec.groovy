/*
 * Copyright (c) 2025 EmeraldPay Ltd, All Rights Reserved.
 * Copyright (c) 2020 EmeraldPay Inc, All Rights Reserved.
 * Copyright (c) 2016-2017 Infinitape Inc, All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.emeraldpay.etherjar.rpc

import com.fasterxml.jackson.databind.type.TypeFactory
import io.emeraldpay.etherjar.hex.HexQuantity
import io.emeraldpay.etherjar.rpc.json.BlockJson
import io.emeraldpay.etherjar.rpc.json.TraceItemJson
import io.emeraldpay.etherjar.rpc.json.TransactionJson
import spock.lang.Specification

import java.text.SimpleDateFormat

class JacksonRpcConverterSpec extends Specification {

    JacksonRpcConverter jacksonRpcConverter = new JacksonRpcConverter()
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z")

    def setup() {
        sdf.setTimeZone(TimeZone.getTimeZone('UTC'))
    }

    def "converts batch with one item"() {
        setup:
        InputStream json = JacksonEthRpcConverterSpec.classLoader.getResourceAsStream("batch/one-item.json")
        def target = [
                1: TypeFactory.defaultInstance().constructType(TransactionJson)
        ]
        when:
        def act = jacksonRpcConverter.parseBatch(json, target)
        then:
        act.size() == 1
        act[0].result instanceof TransactionJson
        act[0].result.with { TransactionJson tx ->
            tx.hash.toHex() == "0x8d8367acc4c8f17fa6b9e8a856833b3406b200f96a5fa98018128411b1f0c6d1"
        }

    }

    def "converts batch with few similar items"() {
        setup:
        InputStream json = JacksonEthRpcConverterSpec.classLoader.getResourceAsStream("batch/similar-items.json")
        def target = [
                1: TypeFactory.defaultInstance().constructType(BlockJson),
                2: TypeFactory.defaultInstance().constructType(BlockJson),
                3: TypeFactory.defaultInstance().constructType(BlockJson)
        ]
        when:
        def act = jacksonRpcConverter.parseBatch(json, target)
        then:
        act.size() == 3
        act[0].result instanceof BlockJson
        act[0].result.with { BlockJson block ->
            block.hash.toHex() == "0x4eeb9aa586c63c0f1ce033e6c6fb44b4db1ffe8c5e19c93e2b768c71b5f9cb9c"
        }
        act[1].result instanceof BlockJson
        act[1].result.with { BlockJson block ->
            block.hash.toHex() == "0xcfef94017c51845ba69fa3c70ea6ae5dc9664649e6252c2a2d4e0300121c8454"
        }
        act[2].result instanceof BlockJson
        act[2].result.with { BlockJson block ->
            block.hash.toHex() == "0xe8df6e70c67cbb1a79304ec4b93d2e83b7578fc718dd344a4a26811be713da8a"
        }
    }

    def "converts batch with few different items"() {
        setup:
        InputStream json = JacksonEthRpcConverterSpec.classLoader.getResourceAsStream("batch/many-items.json")
        def target = [
                1: TypeFactory.defaultInstance().constructType(BlockJson),
                2: TypeFactory.defaultInstance().constructType(TransactionJson),
                3: TypeFactory.defaultInstance().constructType(Boolean),
                4: TypeFactory.defaultInstance().constructType(String),
                5: TypeFactory.defaultInstance().constructType(String),
                6: TypeFactory.defaultInstance().constructType(String)
        ]
        when:
        def act = jacksonRpcConverter.parseBatch(json, target)
        then:
        act.size() == 6
        act[0].id == 4
        act[0].result == "0x86ad41c878a0f27cbdb399ac71770a691b19f1fe"

        act[1].id == 3
        act[1].result == false

        act[2].id == 6
        act[2].result == "0x2a"

        act[3].id == 2
        act[3].result == null

        act[4].id == 1
        act[4].result instanceof BlockJson
        act[4].result.with { BlockJson block ->
            block.hash.toHex() == "0x4eeb9aa586c63c0f1ce033e6c6fb44b4db1ffe8c5e19c93e2b768c71b5f9cb9c"
        }

        act[5].id == 5
        act[5].result == "0x435901"
    }

    def "Can parse a list"() {
        setup:
        def rpcCall = RpcCall.create("test", HexQuantity.class).asArray()
        def json = '{"id":1, "result": ["0x123", "0x456", "0x789"]}'
        when:
        def act = jacksonRpcConverter.fromJson(new ByteArrayInputStream(json.getBytes()), rpcCall.jsonType)
        then:
        act instanceof HexQuantity[]
        with(act as HexQuantity[]) {
            size() == 3
            it[0] == HexQuantity.from("0x123")
            it[1] == HexQuantity.from("0x456")
            it[2] == HexQuantity.from("0x789")
        }
    }
}
