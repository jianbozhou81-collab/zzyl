package com.zzyl.nursing.controller;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.json.JSONUtil;
import com.zzyl.common.utils.PDFUtil;
import com.zzyl.common.utils.deepseek.ChatClient;
import com.zzyl.framework.config.properties.DeepseekProperties;
import com.zzyl.nursing.dto.NursingDetailDto;
import com.zzyl.nursing.vo.health.HealthReportVo;
import com.zzyl.oss.client.OSSAliyunFileStorageService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.zzyl.common.annotation.Log;
import com.zzyl.common.core.controller.BaseController;
import com.zzyl.common.core.domain.AjaxResult;
import com.zzyl.common.enums.BusinessType;
import com.zzyl.nursing.domain.HealthAssessment;
import com.zzyl.nursing.service.IHealthAssessmentService;
import com.zzyl.common.utils.poi.ExcelUtil;
import com.zzyl.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 健康评估Controller
 * 
 * @author ruoyi
 * @date 2026-06-01
 */
@RestController
@RequestMapping("/nursing/healthAssessment")
public class HealthAssessmentController extends BaseController
{
    @Autowired
    private IHealthAssessmentService healthAssessmentService;

    @Autowired
    private OSSAliyunFileStorageService ossAliyunFileStorageService;
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private DeepseekProperties deepseekProperties;


    /**
     * 查询健康评估列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:healthAssessment:list')")
    @GetMapping("/list")
    public TableDataInfo list(HealthAssessment healthAssessment)
    {
        startPage();
        List<HealthAssessment> list = healthAssessmentService.selectHealthAssessmentList(healthAssessment);
        return getDataTable(list);
    }

    /**
     * 导出健康评估列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:healthAssessment:export')")
    @Log(title = "健康评估", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, HealthAssessment healthAssessment)
    {
        List<HealthAssessment> list = healthAssessmentService.selectHealthAssessmentList(healthAssessment);
        ExcelUtil<HealthAssessment> util = new ExcelUtil<HealthAssessment>(HealthAssessment.class);
        util.exportExcel(response, list, "健康评估数据");
    }

    /**
     * 获取健康评估详细信息
     */
    @PreAuthorize("@ss.hasPermi('nursing:healthAssessment:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(healthAssessmentService.selectHealthAssessmentById(id));
    }

    /**
     * 新增健康评估
     */
    @PreAuthorize("@ss.hasPermi('nursing:healthAssessment:add')")
    @Log(title = "健康评估", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody NursingDetailDto nursingDetailDto)
    {
        long id =healthAssessmentService.insertHealthAssessment(nursingDetailDto);
        return success(id);
    }

    /**
     * 修改健康评估
     */
    @PreAuthorize("@ss.hasPermi('nursing:healthAssessment:edit')")
    @Log(title = "健康评估", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody HealthAssessment healthAssessment)
    {
        return toAjax(healthAssessmentService.updateHealthAssessment(healthAssessment));
    }

    /**
     * 删除健康评估
     */
    @PreAuthorize("@ss.hasPermi('nursing:healthAssessment:remove')")
    @Log(title = "健康评估", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(healthAssessmentService.deleteHealthAssessmentByIds(ids));
    }
    /*
    * 上传体检报告文件
    * */
    @PostMapping("/upload")
    public AjaxResult upload(MultipartFile file, String idCardNo) throws IOException {
        // 存储文件到阿里oss

        //定义文件名
        String originalFilename = file.getOriginalFilename();//xxxxx.pdf
        String backName = originalFilename.substring(originalFilename.lastIndexOf("."));//..pdf
        String fileName = UUID.randomUUID().toString() + backName;//uuid随机名字.pdf
        //上传oss
        String url = ossAliyunFileStorageService.store(fileName, file.getInputStream());

        // 通过工具类读取到存储文件中的内容
        String text = PDFUtil.pdfToString(file.getInputStream());

        // 将读取到的内容储存到redis中键设置为idCardNo
        redisTemplate.opsForValue().set(idCardNo,text);


        // 响应数据
        AjaxResult ajax = AjaxResult.success();// 本质上就是一个hashmap键值对集合
        ajax.put("fileName",url);
        ajax.put("url",url);
        ajax.put("originalFilename",file.getOriginalFilename());
        return ajax;
    }
    
}
