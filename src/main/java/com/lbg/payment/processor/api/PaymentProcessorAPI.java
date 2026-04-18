package com.lbg.payment.processor.api;

import com.lbg.payment.processor.dto.PaymentOutcomeDTO;
import com.lbg.payment.processor.dto.ProcessingStats;
import com.lbg.payment.processor.dto.ReportSummaryDTO;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * API interface that exposes common endpoints for payment processor controllers.
 *
 * Controllers can implement this interface and override only the endpoints
 * they need. Default implementations throw UnsupportedOperationException to
 * make it explicit when an endpoint isn't implemented.
 */
@RequestMapping("/api")
@Validated
public interface PaymentProcessorAPI {

	/**
	 * GET /api/metrics/summary
	 */
	@GetMapping("/metrics/summary")
	default ResponseEntity<ProcessingStats> getMetricsSummary() {
		throw new UnsupportedOperationException("getMetricsSummary not implemented");
	}

	/**
	 * GET /api/reports/summary
	 */

	 @GetMapping("/reports/summary")
	 default ResponseEntity<ReportSummaryDTO> getReportsSummary(
	         @RequestParam(name = "start", required = true)
	         @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
	         java.time.OffsetDateTime startDateTime,
	         @RequestParam(name = "end", required = true)
	         @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME)
	         java.time.OffsetDateTime endDateTime
	 ) {
	     throw new UnsupportedOperationException("getReportsSummary not implemented");
	 }
	 /**
	  * GET /reports/activity
	  */
	@GetMapping("/reports/activity")
	default ResponseEntity<Page<PaymentOutcomeDTO>> getActivity(
			@RequestParam(required = false) String status,
			@RequestParam(required = false) String accountId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "lastUpdated,desc") String sort)
	{
		throw new UnsupportedOperationException("getActivity not implemented");
	}

	/**
	 * GET /api/accounts/{accountId}/history
	 */
	@GetMapping("/accounts/{accountId}/history")
	default ResponseEntity<List<PaymentOutcomeDTO>> getAccountHistory(@PathVariable("accountId") String accountId) {
		throw new UnsupportedOperationException("getAccountHistory not implemented");
	}

}
