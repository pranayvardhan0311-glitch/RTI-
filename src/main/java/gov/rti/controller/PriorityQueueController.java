package gov.rti.controller;

import gov.rti.model.RTIRequest;
import gov.rti.model.enums.RequestStatus;
import gov.rti.queue.PriorityQueueManager;
import gov.rti.repository.RTIRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/priority-queue")
public class PriorityQueueController {

    @Autowired
    private PriorityQueueManager priorityQueueManager;

    @Autowired
    private RTIRequestRepository requestRepository;

    @GetMapping
    public ResponseEntity<List<RTIRequest>> getQueueSnapshot() {
        return ResponseEntity.ok(priorityQueueManager.getQueueSnapshot());
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getQueueMetrics() {
        return ResponseEntity.ok(priorityQueueManager.getQueueMetrics());
    }

    @GetMapping("/peek")
    public ResponseEntity<?> peekNext() {
        RTIRequest next = priorityQueueManager.peek();
        if (next == null) {
            return ResponseEntity.ok(Collections.singletonMap("message", "PriorityQueue is currently empty"));
        }
        return ResponseEntity.ok(next);
    }

    @PostMapping("/dequeue")
    public ResponseEntity<?> dequeueNext() {
        RTIRequest dequeued = priorityQueueManager.dequeue();
        if (dequeued == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("message", "PriorityQueue is empty"));
        }
        // Advance status to IN_PROGRESS if SUBMITTED or ASSIGNED
        if (dequeued.getStatus() == RequestStatus.SUBMITTED || dequeued.getStatus() == RequestStatus.ASSIGNED) {
            dequeued.setStatus(RequestStatus.IN_PROGRESS);
            requestRepository.save(dequeued);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("processedRequest", dequeued);
        resp.put("remainingQueueSize", priorityQueueManager.size());
        resp.put("message", "Next highest-priority request dispatched to CPIO desk");
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/rebuild")
    public ResponseEntity<?> rebuildQueue() {
        List<RTIRequest> active = requestRepository.findAllActiveForQueue();
        priorityQueueManager.rebuildQueue(active);
        Map<String, Object> resp = new HashMap<>();
        resp.put("rebuiltSize", priorityQueueManager.size());
        resp.put("metrics", priorityQueueManager.getQueueMetrics());
        return ResponseEntity.ok(resp);
    }
}
