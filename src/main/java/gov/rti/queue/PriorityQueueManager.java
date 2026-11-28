package gov.rti.queue;

import gov.rti.model.RTIRequest;
import gov.rti.model.enums.Priority;
import gov.rti.model.enums.RequestStatus;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * PriorityQueueManager
 * Encapsulates the Java PriorityQueue data structure for high-performance RTI request prioritization.
 * Ensures thread-safety using ReentrantReadWriteLock.
 */
@Component
public class PriorityQueueManager {

    private final PriorityQueue<RTIRequest> queue;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public PriorityQueueManager() {
        this.queue = new PriorityQueue<>(50, new RTIRequestComparator());
    }

    /**
     * Enqueues an active RTI request for processing.
     */
    public boolean enqueue(RTIRequest request) {
        if (request == null || request.getStatus() == RequestStatus.COMPLETED) {
            return false;
        }
        lock.writeLock().lock();
        try {
            // Remove previous instance if already in queue to update position
            queue.removeIf(r -> r.getId() != null && r.getId().equals(request.getId()));
            return queue.offer(request);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Retrieves and removes the highest priority request from the queue.
     */
    public RTIRequest dequeue() {
        lock.writeLock().lock();
        try {
            return queue.poll();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Inspects the next highest priority request without removing it.
     */
    public RTIRequest peek() {
        lock.readLock().lock();
        try {
            return queue.peek();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Removes a specific request from the priority queue (e.g. on completion or reassignment).
     */
    public boolean remove(UUID requestId) {
        if (requestId == null) return false;
        lock.writeLock().lock();
        try {
            return queue.removeIf(r -> requestId.equals(r.getId()));
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Returns an ordered snapshot list of all requests currently waiting in the priority queue.
     */
    public List<RTIRequest> getQueueSnapshot() {
        lock.readLock().lock();
        try {
            // Create a sorted copy to return elements in priority order without mutating the queue
            List<RTIRequest> list = new ArrayList<>(queue);
            list.sort(new RTIRequestComparator());
            return list;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Rebuilds and rebalances the priority queue from database records.
     */
    public void rebuildQueue(Collection<RTIRequest> activeRequests) {
        lock.writeLock().lock();
        try {
            queue.clear();
            if (activeRequests != null) {
                for (RTIRequest req : activeRequests) {
                    if (req.getStatus() != RequestStatus.COMPLETED) {
                        req.calculateRemainingDays();
                        queue.offer(req);
                    }
                }
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Returns total number of active items in the queue.
     */
    public int size() {
        lock.readLock().lock();
        try {
            return queue.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Returns detailed statistical breakdown of queue contents.
     */
    public Map<String, Object> getQueueMetrics() {
        lock.readLock().lock();
        try {
            Map<String, Object> metrics = new HashMap<>();
            int highCount = 0;
            int medCount = 0;
            int lowCount = 0;
            int lifeOrLibertyCount = 0;
            int approachingCount = 0;
            int overdueCount = 0;

            for (RTIRequest req : queue) {
                if (Boolean.TRUE.equals(req.getIsLifeOrLiberty())) {
                    lifeOrLibertyCount++;
                }
                if (req.getPriority() == Priority.HIGH) highCount++;
                else if (req.getPriority() == Priority.MEDIUM) medCount++;
                else if (req.getPriority() == Priority.LOW) lowCount++;

                int rem = req.calculateRemainingDays();
                if (rem < 0) overdueCount++;
                else if (rem <= 5) approachingCount++;
            }

            metrics.put("totalInQueue", queue.size());
            metrics.put("highPriorityCount", highCount);
            metrics.put("mediumPriorityCount", medCount);
            metrics.put("lowPriorityCount", lowCount);
            metrics.put("lifeOrLibertyEmergencyCount", lifeOrLibertyCount);
            metrics.put("approachingDeadlineCount", approachingCount);
            metrics.put("overdueInQueueCount", overdueCount);
            metrics.put("nextInLine", queue.peek() != null ? queue.peek().getRequestId() : "Queue Empty");

            return metrics;
        } finally {
            lock.readLock().unlock();
        }
    }
}
