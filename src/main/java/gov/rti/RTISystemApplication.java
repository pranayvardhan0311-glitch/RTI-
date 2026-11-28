package gov.rti;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * RTI Request Tracking & Management System
 * Official Government of India Web Application
 * Demonstrating OOP, Java PriorityQueue, Supabase PostgreSQL, and Gemini AI.
 */
@SpringBootApplication
@EnableScheduling
public class RTISystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(RTISystemApplication.class, args);
        System.out.println("=================================================================");
        System.out.println("  RTI TRACKING & MANAGEMENT SYSTEM (GOVERNMENT OF INDIA)");
        System.out.println("  Application started successfully on http://localhost:8080");
        System.out.println("=================================================================");
    }
}
