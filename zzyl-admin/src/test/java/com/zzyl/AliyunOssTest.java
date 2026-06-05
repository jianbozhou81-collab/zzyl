package com.zzyl;

import com.zzyl.oss.client.OSSAliyunFileStorageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.UUID;

@SpringBootTest
@Component
public class AliyunOssTest {
    @Autowired
    private OSSAliyunFileStorageService ossAliyunFileStorageService;

    @Test
    public void testOss() throws FileNotFoundException {
        String picturename = UUID.randomUUID().toString();
        String url = ossAliyunFileStorageService.store(picturename+".pdf", new FileInputStream("D:\\javadevelop\\03阶段：中州养老配套资料\\中州养老（就业班2阶段）\\day04-智能评估\\资料\\体检报告-刘爱国-男-69岁.pdf"));
        System.out.println(url);

    }
}
