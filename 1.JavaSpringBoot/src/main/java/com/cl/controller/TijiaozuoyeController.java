package com.cl.controller;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

import com.cl.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.cl.annotation.IgnoreAuth;

import com.cl.entity.TijiaozuoyeEntity;
import com.cl.entity.ZuoyeEntity;
import com.cl.entity.view.TijiaozuoyeView;

import com.cl.service.TijiaozuoyeService;
import com.cl.service.ZuoyeService;
import com.cl.service.TokenService;
import com.cl.utils.PageUtils;
import com.cl.utils.R;
import com.cl.utils.MPUtil;
import com.cl.utils.CommonUtil;
import java.io.IOException;

/**
 * 提交作业
 * 后端接口
 * @author 
 * @email 
 * @date 2024-04-07 23:47:46
 */
@RestController
@RequestMapping("/tijiaozuoye")
public class TijiaozuoyeController {
    @Autowired
    private TijiaozuoyeService tijiaozuoyeService;

    // 注入作业服务，用于截止时间校验
    @Autowired
    private ZuoyeService zuoyeService;



    


    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,TijiaozuoyeEntity tijiaozuoye,
		HttpServletRequest request){
		String tableName = request.getSession().getAttribute("tableName").toString();
		if(tableName.equals("jiaoshi")) {
			tijiaozuoye.setJiaoshigonghao((String)request.getSession().getAttribute("username"));
		}
		if(tableName.equals("xuesheng")) {
			tijiaozuoye.setXuehao((String)request.getSession().getAttribute("username"));
		}
        EntityWrapper<TijiaozuoyeEntity> ew = new EntityWrapper<TijiaozuoyeEntity>();

		PageUtils page = tijiaozuoyeService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tijiaozuoye), params), params));

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,TijiaozuoyeEntity tijiaozuoye, 
		HttpServletRequest request){
        EntityWrapper<TijiaozuoyeEntity> ew = new EntityWrapper<TijiaozuoyeEntity>();

		PageUtils page = tijiaozuoyeService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, tijiaozuoye), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( TijiaozuoyeEntity tijiaozuoye){
       	EntityWrapper<TijiaozuoyeEntity> ew = new EntityWrapper<TijiaozuoyeEntity>();
      	ew.allEq(MPUtil.allEQMapPre( tijiaozuoye, "tijiaozuoye")); 
        return R.ok().put("data", tijiaozuoyeService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(TijiaozuoyeEntity tijiaozuoye){
        EntityWrapper< TijiaozuoyeEntity> ew = new EntityWrapper< TijiaozuoyeEntity>();
 		ew.allEq(MPUtil.allEQMapPre( tijiaozuoye, "tijiaozuoye")); 
		TijiaozuoyeView tijiaozuoyeView =  tijiaozuoyeService.selectView(ew);
		return R.ok("查询提交作业成功").put("data", tijiaozuoyeView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        TijiaozuoyeEntity tijiaozuoye = tijiaozuoyeService.selectById(id);
		tijiaozuoye = tijiaozuoyeService.selectView(new EntityWrapper<TijiaozuoyeEntity>().eq("id", id));
        return R.ok().put("data", tijiaozuoye);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        TijiaozuoyeEntity tijiaozuoye = tijiaozuoyeService.selectById(id);
		tijiaozuoye = tijiaozuoyeService.selectView(new EntityWrapper<TijiaozuoyeEntity>().eq("id", id));
        return R.ok().put("data", tijiaozuoye);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody TijiaozuoyeEntity tijiaozuoye, HttpServletRequest request){
    	tijiaozuoye.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(tijiaozuoye);
        tijiaozuoyeService.insert(tijiaozuoye);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @RequestMapping("/add")
    public R add(@RequestBody TijiaozuoyeEntity tijiaozuoye, HttpServletRequest request){
    	// 作业截止时间校验：按作业名称查询 zuoye 表，取第一条截止时间非空的记录
    	List<ZuoyeEntity> zuoyeList = zuoyeService.selectList(new EntityWrapper<ZuoyeEntity>()
    			.eq("zuoyemingcheng", tijiaozuoye.getZuoyemingcheng()));
    	if (zuoyeList != null && !zuoyeList.isEmpty()) {
    		for (ZuoyeEntity zuoye : zuoyeList) {
    			if (zuoye.getJiezhi() != null) {
    				if (new Date().after(zuoye.getJiezhi())) {
    					return R.error("该作业已截止，无法提交");
    				}
    				break;
    			}
    		}
    	}
    	// 提交时间与状态自动填充
    	if (tijiaozuoye.getTijiaoshijian() == null) {
    		tijiaozuoye.setTijiaoshijian(new Date());
    	}
    	tijiaozuoye.setZhuangtai("已提交");
    	// 上传文件自动重命名为「学号_姓名_作业名.扩展名」
    	try {
    		tijiaozuoye.setZuoyefujian(renameUploadFiles(tijiaozuoye, request));
    	} catch (Exception e) {
    		// 重命名失败不影响正常提交
    		e.printStackTrace();
    	}
    	tijiaozuoye.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(tijiaozuoye);
        tijiaozuoyeService.insert(tijiaozuoye);
        return R.ok();
    }

    /**
     * 把提交的附件在服务器上重命名为「学号_姓名_作业名.扩展名」
     * 多个文件用英文逗号分隔，标准名后追加 _1、_2 序号
     */
    private String renameUploadFiles(TijiaozuoyeEntity tijiaozuoye, HttpServletRequest request) throws Exception {
    	String zuoyefujian = tijiaozuoye.getZuoyefujian();
    	if (StringUtils.isBlank(zuoyefujian)) {
    		return zuoyefujian;
    	}
    	// 学号优先取 session 中的 username（学生表），否则取实体字段
    	String xuehao = null;
    	Object tableName = request.getSession().getAttribute("tableName");
    	if (tableName != null && "xuesheng".equals(tableName.toString())) {
    		Object username = request.getSession().getAttribute("username");
    		if (username != null) {
    			xuehao = username.toString();
    		}
    	}
    	if (StringUtils.isBlank(xuehao)) {
    		xuehao = tijiaozuoye.getXuehao();
    	}
    	String xingming = tijiaozuoye.getXingming();
    	String zuoyemingcheng = tijiaozuoye.getZuoyemingcheng();
    	// 文件目录与 FileController 保持一致
    	File dir = new File(ResourceUtils.getURL("classpath:static").getPath(), "file");
    	String[] files = zuoyefujian.split(",");
    	List<String> newPaths = new ArrayList<String>();
    	for (int i = 0; i < files.length; i++) {
    		String path = files[i] == null ? "" : files[i].trim();
    		if (StringUtils.isBlank(path)) {
    			continue;
    		}
    		File src = new File(dir, new File(path).getName());
    		// 文件不存在时静默跳过，不影响提交
    		if (!src.exists()) {
    			newPaths.add(path);
    			continue;
    		}
    		// 保留原扩展名
    		String originalName = src.getName();
    		String ext = "";
    		int dotIndex = originalName.lastIndexOf(".");
    		if (dotIndex >= 0) {
    			ext = originalName.substring(dotIndex);
    		}
    		String baseName = cleanFileName((xuehao == null ? "" : xuehao) + "_"
    				+ (xingming == null ? "" : xingming) + "_"
    				+ (zuoyemingcheng == null ? "" : zuoyemingcheng));
    		// 多文件时标准名后追加序号
    		if (files.length > 1) {
    			baseName = baseName + "_" + (i + 1);
    		}
    		File dest = new File(dir, baseName + ext);
    		if (dest.exists()) {
    			dest = new File(dir, baseName + "_" + System.currentTimeMillis() + ext);
    		}
    		try {
    			Files.move(src.toPath(), dest.toPath());
    			newPaths.add("file/" + dest.getName());
    		} catch (Exception e) {
    			// 单个文件重命名失败时保留原路径，不影响提交
    			newPaths.add(path);
    		}
    	}
    	return String.join(",", newPaths);
    }

    /**
     * 清洗文件名中不允许的字符
     */
    private String cleanFileName(String name) {
    	if (name == null) {
    		return "";
    	}
    	return name.replaceAll("[\\\\/:*?\"<>|\\s]+", "_");
    }



    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    public R update(@RequestBody TijiaozuoyeEntity tijiaozuoye, HttpServletRequest request){
        //ValidatorUtils.validateEntity(tijiaozuoye);
        tijiaozuoyeService.updateById(tijiaozuoye);//全部更新
        return R.ok();
    }



    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        tijiaozuoyeService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
	








}
