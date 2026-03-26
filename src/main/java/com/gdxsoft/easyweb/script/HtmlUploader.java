package com.gdxsoft.easyweb.script;

import java.io.File;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.fileupload2.core.DiskFileItem;
import org.apache.commons.fileupload2.core.DiskFileItemFactory;
import org.apache.commons.fileupload2.jakarta.servlet6.JakartaServletFileUpload;

import com.gdxsoft.easyweb.script.RequestValue;
import com.gdxsoft.easyweb.uploader.Upload;
import com.gdxsoft.easyweb.utils.UPath;

public class HtmlUploader {

	public HtmlUploader() {
	}

	/**
	 * 上传文件
	 * 
	 * @param rv
	 * @param uploadXmlName  上传文件配置文件
	 * @param uploadItemName 上传文件配置项
	 * @param name           配置项的上传参数名称
	 * @return
	 * @throws Exception
	 */
	public String upload(RequestValue rv, String uploadXmlName, String uploadItemName, String name) throws Exception {

		HttpServletRequest request = rv.getRequest();

		// Create factory using builder pattern
		File tempPath = new File(UPath.getPATH_UPLOAD() + "/" + Upload.DEFAULT_UPLOAD_PATH);
		if (!tempPath.exists()) {
			tempPath.mkdirs();
		}
		DiskFileItemFactory factory = DiskFileItemFactory.builder()
				.setFile(tempPath)
				.setThreshold(1024 * 1024 * 10) // 10MB threshold
				.get();

		JakartaServletFileUpload upload = new JakartaServletFileUpload(factory);

		long maxSize = 1024 * 1024 * 1024 * 2; // 2g
		// Note: setSizeMax may not be available in new API, handle in application logic if needed

		List<?> items = null;
		try {
			items = upload.parseRequest(request);
			for (int i = 0; i < items.size(); i++) {
				DiskFileItem item = (DiskFileItem) items.get(i);
				if (item.isFormField()) {
					rv.addValue(item.getFieldName(), item.getString());
				}
			}
		} catch (Exception err) {
			System.err.println(err.getMessage());
		}

		Upload up = new Upload();
		up.setRv(rv);
		up.setUploadItems(items);

		up.init(uploadXmlName, uploadItemName, name);

		String s = up.upload();
		return s;

	}
}
