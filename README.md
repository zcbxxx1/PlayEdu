<p align="center"><a href="https://www.sslbear.com?from=playedu">SSLBear - 云服务域名证书守护者|7x24小时监护让域名证书永不过期</a></p>

<p align="center">
<img src="https://meedu.cloud.oss.meedu.vip/playedu/%E5%A4%B4%E5%9B%BE.jpg"/>
</p>

<h4 align="center">
  <a href="http://www.playeduos.com">PlayEdu官网</a> |
  <a href="https://www.playeduos.com/function.html">PlayEdu商业版</a> |
  <a href="https://faq.playeduos.com/opensource-maintenance-handbook/article/t08o2iHfLR">部署文档</a> |
  <a href="https://www.playeduos.com/demo.html">开源版演示站</a>
</h4>

PlayEdu 是由白书科技团队经营多年线上教培领域打造出的一款业内领先的线上培训解决方案。PlayEdu 基于 Java + MySQL 开发，采用前后端分离模式，前端核心框架为 React18，后端核心框架为 SpringBoot3。开源版本提供部门管理、学员管理、在线视频学习、学员进度追踪、视频私有化存储等基础培训功能。  
**针对企业级培训场景，我们精心打造了“功能更多、响应更快、并发更强”的企业版本，满足企业多样化的培训需求。企业版本支持音视频学习、文档在线预览、线上考试、学习任务等多种学习方式，并提供多重安全防护，如视频转码加密、防盗链、学习防快进、防挂机等。同时，我们集成了企业微信、钉钉、飞书等主流办公系统，帮助企业快速部署专属培训平台！**

## 🚀 快速上手

拉取代码：

```
git clone --branch main https://gitee.com/playeduxyz/playedu.git playedu
```

构建镜像：

```
cd playedu && docker-compose up -d
```

命令执行完成以后，打开您的浏览器，输入 `http://localhost:9900` 即可访问后台管理界面，默认管理员账号和密码 `admin@playedu.xyz / playedu` 。

- PC 端口 `http://localhost:9800`
- H5 端口 `http://localhost:9801`
- API 端口 `http://localhost:9700`

## 容器镜像（GHCR）

仓库通过 GitHub Actions 自动构建并推送镜像：

- 镜像地址：`ghcr.io/zcbxxx1/playedu`
- 触发条件：`main` 分支推送、`v*` 或数字开头的 tag、手动 `workflow_dispatch`
- 标签：`latest`（`main`）、分支名、tag 名、`sha-<commit>`；PR 仅构建不推送
- 工作流文件：`.github/workflows/docker-image.yml`

如果仓库是私有的，GHCR 包默认也是私有，需要在 GitHub Packages 设置中调整访问权限。

## 自动字幕

当前仓库已支持通过 Docker Compose 同时启动 `MySQL + MinIO + ahmetoner/whisper-asr-webservice`。默认配置下：

- 管理后台上传视频并完成合并后，只会先写入字幕任务队列
- 独立字幕 worker 会按配置并发数从队列消费任务，并支持失败自动重试
- 应用重启后，未完成的处理中任务会自动恢复到队列继续执行
- PlayEdu 会先在本地容器内抽取标准化音轨，再交给字幕服务处理
- 原视频和生成的字幕文件 `webvtt(.vtt)` 都会存回当前 `MinIO`
- PC/H5 播放器会自动加载已生成的字幕
- 字幕服务调用已通过适配层隔离，后续替换为其它 provider 时不需要重写资源上传和课时业务流程
- 管理后台“视频”页支持查看字幕任务列表、状态、失败原因、开始时间、完成时间和重试次数

可通过 `.env` 调整以下参数：

- `PLAYEDU_DB_PASS=Db7Qm2Lp9Xs4Kv8Nc5Rh`
- `MINIO_ROOT_USERNAME=zcb`
- `MINIO_ROOT_PASSWORD=Mi6Tp3Vz8Qw2Nk9Ls4Xd`
- `MINIO_PORT=9002`
- `MINIO_CONSOLE_PORT=9003`
- `PLAYEDU_SUBTITLE_ENABLED=true`
- `PLAYEDU_SUBTITLE_PROVIDER=whisper`
- `PLAYEDU_SUBTITLE_LANGUAGE=zh`
- `PLAYEDU_SUBTITLE_EXTRACT_AUDIO_BEFORE_TRANSCRIBE=true`
- `PLAYEDU_SUBTITLE_FFMPEG_COMMAND=ffmpeg`
- `PLAYEDU_SUBTITLE_AUDIO_FORMAT=wav`
- `PLAYEDU_SUBTITLE_AUDIO_SAMPLE_RATE=16000`
- `PLAYEDU_SUBTITLE_AUDIO_CHANNELS=1`
- `PLAYEDU_SUBTITLE_QUEUE_CONCURRENCY=1`
- `PLAYEDU_SUBTITLE_QUEUE_POLL_INTERVAL_MS=5000`
- `PLAYEDU_SUBTITLE_QUEUE_RETRY_MAX_ATTEMPTS=3`
- `PLAYEDU_SUBTITLE_QUEUE_RETRY_DELAY_SECONDS=60`
- `WHISPER_ASR_ENGINE=faster_whisper`
- `WHISPER_ASR_MODEL=small`

后台系统配置里的 S3 参数应填写为 MinIO：

- `AccessKey` = `MINIO_ROOT_USERNAME`
- `SecretKey` = `MINIO_ROOT_PASSWORD`
- `Bucket` = `playedu`
- `Region` = `us-east-1`
- `Endpoint` = `http://minio:9000`

如果需要更高识别精度，可以把 `WHISPER_ASR_MODEL` 调整为 `medium` 或 `large-v3`，但 CPU 和内存占用会明显提高。

这些默认密钥仅用于本地快速启动示例，正式环境请在 `.env` 中替换为你自己的随机值。

## 🔰️ 软件安全

安全问题应该通过邮件私下报告给 tengyongzhi@playeduos.com。 您将在 24 小时内收到回复，如果因为某些原因您没有收到回复，请通过回复原始邮件的方式跟进，以确保我们收到了您的原始邮件。

## 👁 界面预览

![学员端口界面预览](https://meedu.cloud.oss.meedu.vip/playedu/%E5%89%8D%E5%8F%B0%E9%A1%B5%E9%9D%A2.jpg)

![管理后台界面预览](https://meedu.cloud.oss.meedu.vip/playedu/%E5%90%8E%E5%8F%B0%E9%A1%B5%E9%9D%A2.jpg)

## 📃 使用须知

- **1.版权归属**： 杭州白书科技有限公司对 PlayEdu 开源版拥有完整版权，所有使用权保留。
- **2.代码修改**： 在遵守相关开源协议的严格前提下，允许对 PlayEdu 开源版代码进行修改。修改时，必须在代码中加入明确备注，详细记录每一处修改的具体内容。
- **3.版权保护**： 严令禁止删除、修改或篡改源代码中的版权信息及开源说明文件，侵犯版权的行为将面临法律追究。
- 在任何使用场景下，必须严格保留 PlayEdu 开源版页面及代码中的原有版权信息，包括不限于 “Designed By PlayEdu” 页面版权标识、官网链接以及代码中的开源说明等，一旦出现侵犯版权的行为，将承担相应法律责任。
