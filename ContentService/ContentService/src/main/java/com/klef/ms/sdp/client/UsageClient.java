package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.klef.ms.sdp.dto.UsageRequest;


@FeignClient(name = "UsageService")
public interface UsageClient {

	@PostMapping("/usage/record")
	void recordUsage(@RequestBody UsageRequest request);

}
