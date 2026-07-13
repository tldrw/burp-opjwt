# OpJWT

[![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=flat&logo=openjdk)](https://adoptium.net/)
[![Burp](https://img.shields.io/badge/Burp-Montoya%20API-orange?style=flat)](https://portswigger.net/burp)
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

一款用于 JWT 安全评估的 Burp Suite 扩展。OpJWT 自动检测代理流量中的 JWT Token，支持解码、字典爆破及算法混淆攻击。

[English](README.md) | 简体中文

## 功能特性

- **被动扫描** — 实时检测并破解 HTTP 流量中的 JWT
- **Dashboard 面板** — 表格展示所有已发现的 Token，支持请求/响应详情查看
- **Decode 面板** — 手动 JWT 解码，支持实时签名验证和时间戳解析
- **Config 面板** — 可自定义字典路径、爆破模式和日志输出
- **算法混淆攻击** — 将 RS/ES/PS/EdDSA 算法作为 HMAC 尝试破解
- **编码变体** — None、Base64 编码、Base64 解码、MD5 四种模式
- **字典驱动** — 每行一个密钥候选，支持混合格式

## 功能面板

### Dashboard

自动捕获代理流量中的 JWT Token。表格展示 URL、算法、已破解密钥、编码模式和状态。右键行可复制密钥或发送至 Decode 面板。选中任意行可查看原始 HTTP 请求和响应。

### Decode

手动 JWT 分析工具。粘贴 Token 即可即时解码 Header 和 Payload，解析 `iat`/`nbf`/`exp` 时间戳，并验证签名。支持全部编码模式。

### Config

| 配置项 | 默认值 | 说明 |
|---|---|---|
| BRUTE_MODE | ALL | 爆破时使用的编码模式（ALL / None / Base64 (Enc) / Base64 (Dec) / MD5） |
| Dictionary File Path | `jwt.txt` | 字典文件路径 |
| Result Log Path | `opjwt_log.yaml` | 爆破结果日志路径 |

## 安装

### 下载

从 [Releases](https://github.com/opsqw/burp-opjwt/releases) 页面获取最新的预构建 JAR，在 Burp Suite 的 **Extender** 标签页中加载即可。

### 源码编译

需要 JDK 17+ 和 Gradle。

```bash
git clone https://github.com/opsqw/burp-opjwt.git
cd burp-opjwt
./gradlew build
```

在 Burp Suite 的 Extender 标签页中加载 `build/libs/` 目录下生成的 JAR 文件。

## 字典

每行一个密钥候选，爆破器会使用选定的编码模式逐一测试：

```
password
5f4dcc3b5aa765d61d8327deb882cf99
cGFzc3dvcmQ=
```

## 许可证

[MIT](LICENSE)
