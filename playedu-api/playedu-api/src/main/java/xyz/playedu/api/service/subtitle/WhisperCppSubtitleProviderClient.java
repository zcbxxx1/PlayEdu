/*
 * Copyright (C) 2023 杭州白书科技有限公司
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
package xyz.playedu.api.service.subtitle;

import java.io.File;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import xyz.playedu.common.config.PlayEduConfig;
import xyz.playedu.common.util.StringUtil;

@Component
public class WhisperCppSubtitleProviderClient implements SubtitleProviderClient {

    @Autowired private PlayEduConfig playEduConfig;

    @Override
    public boolean supports(String provider) {
        return "whispercpp".equalsIgnoreCase(provider)
                || "whisper-cpp".equalsIgnoreCase(provider);
    }

    @Override
    public String transcribe(File mediaFile, SubtitleProviderRequest request) {
        RestTemplate restTemplate = createRestTemplate(request.getTimeoutMs());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(mediaFile));
        if (!StringUtil.isEmpty(request.getLanguage())) {
            body.add("language", request.getLanguage());
        }
        if (!StringUtil.isEmpty(request.getResponseFormat())) {
            body.add("response_format", request.getResponseFormat());
        }

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response =
                restTemplate.exchange(
                        playEduConfig.getSubtitleProviderUrl(),
                        HttpMethod.POST,
                        entity,
                        String.class);
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException(
                    "字幕服务请求失败: HTTP " + response.getStatusCode().value());
        }

        String responseBody = response.getBody();
        if (StringUtil.isEmpty(responseBody)) {
            throw new IllegalStateException("字幕服务返回空内容");
        }
        return responseBody;
    }

    private RestTemplate createRestTemplate(Integer timeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeoutMs);
        requestFactory.setReadTimeout(timeoutMs);
        return new RestTemplate(requestFactory);
    }
}
