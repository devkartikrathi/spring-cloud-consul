/*
 * Copyright 2013-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.cloud.consul.model.http.kv;

import java.util.List;

import org.junit.jupiter.api.Test;

import org.springframework.cloud.consul.ConsulAutoConfiguration;
import org.springframework.cloud.consul.ConsulClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Tests that {@link GetValue} is read from a Consul KV response.
 *
 * @author Kartik Rathi
 */
class GetValueTests {

	@Test
	void readsCreateAndModifyIndex() {
		RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8500");
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		ConsulClient client = ConsulAutoConfiguration.createNewConsulClient(RestClientAdapter.create(builder.build()));
		server.expect(requestTo("http://localhost:8500/v1/kv/foo")).andRespond(withSuccess("""
				[{"LockIndex": 0, "Key": "foo", "Flags": 0, "Value": "YmFy",
				"CreateIndex": 100, "ModifyIndex": 200}]""", MediaType.APPLICATION_JSON));

		List<GetValue> values = client.getKVValue("foo", null).getBody();

		assertThat(values).singleElement().satisfies(value -> {
			assertThat(value.getKey()).isEqualTo("foo");
			assertThat(value.getDecodedValue()).isEqualTo("bar");
			assertThat(value.getCreateIndex()).isEqualTo(100L);
			assertThat(value.getModifyIndex()).isEqualTo(200L);
		});
		server.verify();
	}

}
