package client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import dto.UsageRequest;


@FeignClient(name = "UsageService")
public interface UsageClient {

	@PostMapping("/usage/add")
	void recordUsage(@RequestBody UsageRequest request);

}
