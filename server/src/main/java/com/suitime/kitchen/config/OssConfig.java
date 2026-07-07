package com.suitime.kitchen.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.suitime.kitchen.common.BusinessException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OssConfig {

    @Bean(destroyMethod = "shutdown")
    public OSS ossClient(StorageProperties properties) {
        StorageProperties.Oss oss = properties.getOss();
        validate(oss);
        return new OSSClientBuilder().build(oss.getEndpoint(), oss.getAccessKeyId(), oss.getAccessKeySecret());
    }

    private void validate(StorageProperties.Oss oss) {
        if (isBlank(oss.getEndpoint())) {
            throw new BusinessException("OSS Endpoint 未配置");
        }
        if (isBlank(oss.getBucket())) {
            throw new BusinessException("OSS Bucket 未配置");
        }
        if (isBlank(oss.getAccessKeyId())) {
            throw new BusinessException("OSS AccessKeyId 未配置");
        }
        if (isBlank(oss.getAccessKeySecret())) {
            throw new BusinessException("OSS AccessKeySecret 未配置");
        }
        if (isBlank(oss.getPublicBaseUrl())) {
            throw new BusinessException("OSS 公网访问地址未配置");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
