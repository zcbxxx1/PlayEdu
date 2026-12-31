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
package xyz.playedu.common.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class PlayEduConfig {

    @Value("${spring.profiles.active}")
    private String env;

    @Value("${playedu.core.testing}")
    private Boolean testing;

    @Value("${playedu.limiter.duration}")
    private Long limiterDuration;

    @Value("${playedu.limiter.limit}")
    private Long limiterLimit;

    @Value("${playedu.subtitle.enabled:false}")
    private Boolean subtitleEnabled;

    @Value("${playedu.subtitle.auto-generate-on-upload:true}")
    private Boolean subtitleAutoGenerateOnUpload;

    @Value("${playedu.subtitle.provider-url:http://whisper:9000/asr}")
    private String subtitleProviderUrl;

    @Value("${playedu.subtitle.provider:whisper}")
    private String subtitleProvider;

    @Value("${playedu.subtitle.language:zh}")
    private String subtitleLanguage;

    @Value("${playedu.subtitle.task:transcribe}")
    private String subtitleTask;

    @Value("${playedu.subtitle.response-format:vtt}")
    private String subtitleResponseFormat;

    @Value("${playedu.subtitle.timeout-ms:1800000}")
    private Integer subtitleTimeoutMs;

    @Value("${playedu.subtitle.extract-audio-before-transcribe:true}")
    private Boolean subtitleExtractAudioBeforeTranscribe;

    @Value("${playedu.subtitle.ffmpeg-command:ffmpeg}")
    private String subtitleFfmpegCommand;

    @Value("${playedu.subtitle.audio-format:wav}")
    private String subtitleAudioFormat;

    @Value("${playedu.subtitle.audio-sample-rate:16000}")
    private Integer subtitleAudioSampleRate;

    @Value("${playedu.subtitle.audio-channels:1}")
    private Integer subtitleAudioChannels;

    @Value("${playedu.subtitle.queue.concurrency:1}")
    private Integer subtitleQueueConcurrency;

    @Value("${playedu.subtitle.queue.poll-interval-ms:5000}")
    private Long subtitleQueuePollIntervalMs;

    @Value("${playedu.subtitle.queue.retry-max-attempts:3}")
    private Integer subtitleQueueRetryMaxAttempts;

    @Value("${playedu.subtitle.queue.retry-delay-seconds:60}")
    private Integer subtitleQueueRetryDelaySeconds;

    @Value("${playedu.s3.public-endpoint:}")
    private String s3PublicEndpoint;
    /** 演示模式开关：true 时 S3 文件删除会被跳过（仅删 DB 记录），用于演示站。 */
    @Value("${playedu.demo.enabled:false}")
    private Boolean demoEnabled;
}
