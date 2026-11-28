-- ==============================================================================
-- RTI REQUEST TRACKING & MANAGEMENT SYSTEM
-- SUPABASE POSTGRESQL DATABASE SCHEMA
-- Compliant with RTI Act, 2005 (Government of India)
-- ==============================================================================

-- 1. DROP EXISTING TABLES IF ANY (IN CORRECT ORDER)
DROP TABLE IF EXISTS escalations CASCADE;
DROP TABLE IF EXISTS notifications CASCADE;
DROP TABLE IF EXISTS documents CASCADE;
DROP TABLE IF EXISTS request_history CASCADE;
DROP TABLE IF EXISTS rti_requests CASCADE;
DROP TABLE IF EXISTS departments CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- 2. ENUM TYPES
CREATE TYPE user_role AS ENUM ('APPLICANT', 'OFFICER', 'ADMIN');
CREATE TYPE request_priority AS ENUM ('HIGH', 'MEDIUM', 'LOW');
CREATE TYPE request_status AS ENUM (
    'SUBMITTED',
    'ASSIGNED',
    'UNDER_REVIEW',
    'IN_PROGRESS',
    'REPLY_PREPARED',
    'COMPLETED',
    'OVERDUE',
    'ESCALATED'
);
CREATE TYPE doc_type AS ENUM ('SUPPORTING_DOC', 'OFFICIAL_REPLY', 'APPEAL_MEMO');

-- 3. USERS TABLE
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role user_role NOT NULL DEFAULT 'APPLICANT',
    phone VARCHAR(20),
    address TEXT,
    is_bpl BOOLEAN DEFAULT FALSE,
    bpl_card_no VARCHAR(50),
    department_id UUID,
    designation VARCHAR(100),
    employee_id VARCHAR(50),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 4. DEPARTMENTS TABLE
CREATE TABLE departments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    nodal_officer_name VARCHAR(150),
    nodal_officer_email VARCHAR(255),
    contact_phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ADD FOREIGN KEY TO USERS FOR DEPARTMENT
ALTER TABLE users 
ADD CONSTRAINT fk_user_department 
FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL;

-- 5. RTI_REQUESTS TABLE
CREATE TABLE rti_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id VARCHAR(50) UNIQUE NOT NULL,
    applicant_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    department_id UUID NOT NULL REFERENCES departments(id) ON DELETE RESTRICT,
    assigned_officer_id UUID REFERENCES users(id) ON DELETE SET NULL,
    subject VARCHAR(300) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(100) DEFAULT 'General Information',
    is_life_or_liberty BOOLEAN DEFAULT FALSE, -- 48 hours deadline under Sec 7(1)
    priority request_priority NOT NULL DEFAULT 'MEDIUM',
    status request_status NOT NULL DEFAULT 'SUBMITTED',
    submission_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    deadline TIMESTAMP WITH TIME ZONE NOT NULL,
    remaining_days INTEGER,
    is_overdue BOOLEAN DEFAULT FALSE,
    is_escalated BOOLEAN DEFAULT FALSE,
    fee_amount NUMERIC(10, 2) DEFAULT 10.00,
    fee_payment_ref VARCHAR(100) DEFAULT 'BPL_EXEMPTION_OR_ONLINE',
    official_reply_summary TEXT,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 6. REQUEST_HISTORY (AUDIT TIMELINE)
CREATE TABLE request_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID NOT NULL REFERENCES rti_requests(id) ON DELETE CASCADE,
    previous_status request_status,
    new_status request_status NOT NULL,
    actor_id UUID REFERENCES users(id) ON DELETE SET NULL,
    actor_name VARCHAR(150) NOT NULL,
    actor_role user_role NOT NULL,
    remarks TEXT,
    action_type VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 7. DOCUMENTS TABLE
CREATE TABLE documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID NOT NULL REFERENCES rti_requests(id) ON DELETE CASCADE,
    uploaded_by UUID REFERENCES users(id) ON DELETE SET NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    file_size_bytes BIGINT,
    file_url TEXT NOT NULL,
    document_type doc_type NOT NULL DEFAULT 'SUPPORTING_DOC',
    remarks TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 8. NOTIFICATIONS TABLE
CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    request_id UUID REFERENCES rti_requests(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(50) DEFAULT 'INFO',
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 9. ESCALATIONS TABLE
CREATE TABLE escalations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id UUID NOT NULL REFERENCES rti_requests(id) ON DELETE CASCADE,
    escalation_level VARCHAR(50) DEFAULT 'FIRST_APPELLATE_AUTHORITY',
    escalated_by UUID REFERENCES users(id) ON DELETE SET NULL,
    escalated_to_officer_id UUID REFERENCES users(id) ON DELETE SET NULL,
    reason TEXT NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING_FAA_REVIEW',
    resolution_remarks TEXT,
    escalated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE
);

-- INDEXES FOR FAST LOOKUP & PRIORITY QUEUE FETCHING
CREATE INDEX idx_rti_request_id ON rti_requests(request_id);
CREATE INDEX idx_rti_applicant ON rti_requests(applicant_id);
CREATE INDEX idx_rti_department ON rti_requests(department_id);
CREATE INDEX idx_rti_assigned_officer ON rti_requests(assigned_officer_id);
CREATE INDEX idx_rti_status ON rti_requests(status);
CREATE INDEX idx_rti_priority ON rti_requests(priority);
CREATE INDEX idx_rti_deadline ON rti_requests(deadline);
CREATE INDEX idx_request_history_req ON request_history(request_id);
CREATE INDEX idx_documents_req ON documents(request_id);
CREATE INDEX idx_notifications_user ON notifications(user_id);
CREATE INDEX idx_escalations_req ON escalations(request_id);

-- TRIGGER FOR UPDATING updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_departments_updated_at BEFORE UPDATE ON departments FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_rti_requests_updated_at BEFORE UPDATE ON rti_requests FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- SEED DATA
-- 1. DEPARTMENTS (Major Ministries & Departments under Govt. of India)
INSERT INTO departments (id, code, name, description, nodal_officer_name, nodal_officer_email, contact_phone, address) VALUES
('d1111111-1111-1111-1111-111111111101', 'MIN_RAILWAYS', 'Ministry of Railways (Railway Board)', 'Rail transport infrastructure, ticketing, train operations, and safety', 'Shri Rajesh Sharma', 'cpio.railways@nic.in', '+91-11-23388931', 'Rail Bhawan, Raisina Road, New Delhi'),
('d1111111-1111-1111-1111-111111111102', 'DEP_EDUCATION', 'Department of School Education & Literacy', 'Primary, secondary, adult education, CBSE, and Kendriya Vidyalayas', 'Dr. Sunita Verma', 'cpio.education@gov.in', '+91-11-23383936', 'Shastri Bhawan, Dr. Rajendra Prasad Road, New Delhi'),
('d1111111-1111-1111-1111-111111111103', 'MIN_HEALTH', 'Ministry of Health & Family Welfare', 'Public health services, hospitals, drug regulation, and medical infrastructure', 'Dr. Arvind Patel', 'cpio.mohfw@nic.in', '+91-11-23061234', 'Nirman Bhawan, Maulana Azad Road, New Delhi'),
('d1111111-1111-1111-1111-111111111104', 'DEP_FINANCE', 'Department of Revenue & Expenditure (Ministry of Finance)', 'Direct/Indirect taxation, customs, GST, and budget allocation', 'Smt. Meenakshi Iyer', 'cpio.finance@gov.in', '+91-11-23092556', 'North Block, Central Secretariat, New Delhi'),
('d1111111-1111-1111-1111-111111111105', 'MIN_ROAD_HIGHWAYS', 'Ministry of Road Transport & Highways', 'National Highways, expressways, toll plazas, and vehicle regulations', 'Shri Vikram Malhotra', 'cpio.morth@nic.in', '+91-11-23714001', 'Transport Bhawan, 1 Parliament Street, New Delhi'),
('d1111111-1111-1111-1111-111111111106', 'DEP_PERSONNEL', 'Department of Personnel & Training (DoPT)', 'Civil services, recruitment policies, UPSC/SSC, and RTI administration', 'Shri Amit Sen', 'cpio.dopt@nic.in', '+91-11-23092475', 'North Block, New Delhi');

-- 2. USERS
-- Password for all demo accounts: 'Admin@123', 'Officer@123', 'Applicant@123'
INSERT INTO users (id, email, password_hash, full_name, role, phone, address, is_bpl, department_id, designation, employee_id) VALUES
-- ADMIN
('u1111111-1111-1111-1111-111111111101', 'admin@gov.in', '$2a$10$w09ZkMqmI494548V4qM1lujNf/qO1l.4h4E5s6O0h7Zg7M0v9Q3mS', 'Central Nodal Administrator', 'ADMIN', '+91-9811002233', 'DoPT HQ, North Block, New Delhi', false, 'd1111111-1111-1111-1111-111111111106', 'Director (RTI Administration)', 'GOV-ADM-001'),

-- OFFICERS (CPIOs)
('u1111111-1111-1111-1111-111111111102', 'cpio.railways@gov.in', '$2a$10$w09ZkMqmI494548V4qM1lujNf/qO1l.4h4E5s6O0h7Zg7M0v9Q3mS', 'Shri Rajesh Sharma', 'OFFICER', '+91-9876543210', 'Rail Bhawan, New Delhi', false, 'd1111111-1111-1111-1111-111111111101', 'Central Public Information Officer (CPIO)', 'RLY-CPIO-402'),
('u1111111-1111-1111-1111-111111111103', 'cpio.education@gov.in', '$2a$10$w09ZkMqmI494548V4qM1lujNf/qO1l.4h4E5s6O0h7Zg7M0v9Q3mS', 'Dr. Sunita Verma', 'OFFICER', '+91-9876543211', 'Shastri Bhawan, New Delhi', false, 'd1111111-1111-1111-1111-111111111102', 'CPIO & Under Secretary', 'EDU-CPIO-108'),
('u1111111-1111-1111-1111-111111111104', 'cpio.health@gov.in', '$2a$10$w09ZkMqmI494548V4qM1lujNf/qO1l.4h4E5s6O0h7Zg7M0v9Q3mS', 'Dr. Arvind Patel', 'OFFICER', '+91-9876543212', 'Nirman Bhawan, New Delhi', false, 'd1111111-1111-1111-1111-111111111103', 'CPIO (Public Health)', 'HLT-CPIO-204'),

-- APPLICANTS
('u1111111-1111-1111-1111-111111111105', 'applicant@citizen.in', '$2a$10$w09ZkMqmI494548V4qM1lujNf/qO1l.4h4E5s6O0h7Zg7M0v9Q3mS', 'Ramesh Kumar Gupta', 'APPLICANT', '+91-9812345678', 'Plot No. 42, Sector 14, Rohini, New Delhi 110085', false, null, null, null),
('u1111111-1111-1111-1111-111111111106', 'priya.sharma@citizen.in', '$2a$10$w09ZkMqmI494548V4qM1lujNf/qO1l.4h4E5s6O0h7Zg7M0v9Q3mS', 'Priya Sharma', 'APPLICANT', '+91-9988776655', 'Flat 302, Green Valley Apts, Kothrud, Pune, Maharashtra 411038', true, null, null, null);

-- 3. RTI REQUESTS
INSERT INTO rti_requests (id, request_id, applicant_id, department_id, assigned_officer_id, subject, description, category, is_life_or_liberty, priority, status, submission_date, deadline, remaining_days, is_overdue, is_escalated, fee_amount, fee_payment_ref) VALUES
('r1111111-1111-1111-1111-111111111101', 'RTI/2026/00101', 'u1111111-1111-1111-1111-111111111105', 'd1111111-1111-1111-1111-111111111101', 'u1111111-1111-1111-1111-111111111102', 'Information regarding safety audit of Kanpur-Varanasi railway track section', 'Please provide certified copies of the safety inspection reports and ultrasonic flaw detection (USFD) records conducted between Kanpur and Varanasi junction in the calendar year 2025-2026.', 'Railway Safety & Infrastructure', false, 'HIGH', 'IN_PROGRESS', CURRENT_TIMESTAMP - INTERVAL '12 days', CURRENT_TIMESTAMP + INTERVAL '18 days', 18, false, false, 10.00, 'SBI-EPAY-98324792'),

('r1111111-1111-1111-1111-111111111102', 'RTI/2026/00102', 'u1111111-1111-1111-1111-111111111105', 'd1111111-1111-1111-1111-111111111102', 'u1111111-1111-1111-1111-111111111103', 'Fund utilization and teacher vacancies in PM-SHRI Schools in District Pune', 'Kindly provide total funds allocated and expenditure incurred under PM-SHRI school initiative in Pune district. Also provide subject-wise sanctioned vs vacant teacher posts as of 31st January 2026.', 'Education & Vacancies', false, 'MEDIUM', 'UNDER_REVIEW', CURRENT_TIMESTAMP - INTERVAL '8 days', CURRENT_TIMESTAMP + INTERVAL '22 days', 22, false, false, 10.00, 'SBI-EPAY-73921849'),

('r1111111-1111-1111-1111-111111111103', 'RTI/2026/00103', 'u1111111-1111-1111-1111-111111111106', 'd1111111-1111-1111-1111-111111111103', 'u1111111-1111-1111-1111-111111111104', 'URGENT: Availability and pricing guidelines for pediatric emergency medicine injection', 'Information sought urgently under Life or Liberty proviso of Section 7(1) of RTI Act 2005 concerning the emergency supply and certified MRP ceiling of Pediatric Injection in Central Govt hospitals.', 'Emergency Healthcare / Life & Liberty', true, 'HIGH', 'ASSIGNED', CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP + INTERVAL '1 day', 1, false, false, 0.00, 'BPL_EXEMPTION_VERIFIED'),

('r1111111-1111-1111-1111-111111111104', 'RTI/2026/00104', 'u1111111-1111-1111-1111-111111111105', 'd1111111-1111-1111-1111-111111111105', null, 'Toll fee collection records and concession agreement for NH-48 Vadodara-Surat section', 'Please furnish the audited concessionaire toll collection data, total investment recovered, and the stipulated date of expiry of toll collection on NH-48 Vadodara-Surat section as per NHAI norms.', 'Highways & Toll Plazas', false, 'LOW', 'OVERDUE', CURRENT_TIMESTAMP - INTERVAL '35 days', CURRENT_TIMESTAMP - INTERVAL '5 days', -5, true, true, 10.00, 'SBI-EPAY-51928401'),

('r1111111-1111-1111-1111-111111111105', 'RTI/2026/00105', 'u1111111-1111-1111-1111-111111111106', 'd1111111-1111-1111-1111-111111111104', 'u1111111-1111-1111-1111-111111111101', 'Tax refund processing timeline and grievance redressal under Income Tax Ward 14(2)', 'Information on average disposal time of pending rectification petitions under Section 154 for FY 2024-25.', 'Direct Taxes', false, 'MEDIUM', 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '40 days', CURRENT_TIMESTAMP - INTERVAL '10 days', 0, false, false, 0.00, 'BPL_EXEMPTION_VERIFIED');

-- 4. REQUEST HISTORY
INSERT INTO request_history (request_id, previous_status, new_status, actor_id, actor_name, actor_role, remarks, action_type) VALUES
('r1111111-1111-1111-1111-111111111101', null, 'SUBMITTED', 'u1111111-1111-1111-1111-111111111105', 'Ramesh Kumar Gupta', 'APPLICANT', 'Application registered online. Payment of Rs. 10 verified.', 'APPLICATION_SUBMITTED'),
('r1111111-1111-1111-1111-111111111101', 'SUBMITTED', 'ASSIGNED', 'u1111111-1111-1111-1111-111111111101', 'Central Nodal Administrator', 'ADMIN', 'Assigned to CPIO, Ministry of Railways (Shri Rajesh Sharma).', 'REQUEST_ASSIGNED'),
('r1111111-1111-1111-1111-111111111101', 'ASSIGNED', 'IN_PROGRESS', 'u1111111-1111-1111-1111-111111111102', 'Shri Rajesh Sharma', 'OFFICER', 'Track safety reports requisitioned from Northern Railway divisional engineering wing.', 'STATUS_UPDATED'),

('r1111111-1111-1111-1111-111111111104', 'SUBMITTED', 'OVERDUE', null, 'Automated Deadline Daemon', 'ADMIN', 'Statutory 30-day deadline elapsed without response. Auto-escalated to First Appellate Authority.', 'AUTO_ESCALATION');

-- 5. ESCALATIONS
INSERT INTO escalations (request_id, escalation_level, escalated_by, escalated_to_officer_id, reason, status) VALUES
('r1111111-1111-1111-1111-111111111104', 'FIRST_APPELLATE_AUTHORITY', null, 'u1111111-1111-1111-1111-111111111101', 'Mandatory 30-day period lapsed under RTI Act 2005 Sec 7(1). Deemed refusal. Officer inquiry initiated.', 'PENDING_FAA_REVIEW');

-- 6. NOTIFICATIONS
INSERT INTO notifications (user_id, request_id, title, message, notification_type, is_read) VALUES
('u1111111-1111-1111-1111-111111111105', 'r1111111-1111-1111-1111-111111111101', 'RTI Status Update', 'Your RTI request RTI/2026/00101 status is now IN_PROGRESS.', 'STATUS_CHANGE', false),
('u1111111-1111-1111-1111-111111111102', 'r1111111-1111-1111-1111-111111111101', 'High Priority Task in Queue', 'RTI/2026/00101 is queued at position #1 based on priority & deadline proximity.', 'QUEUE_ALERT', false),
('u1111111-1111-1111-1111-111111111105', 'r1111111-1111-1111-1111-111111111104', 'Escalation Notice', 'Your request RTI/2026/00104 has been escalated to the First Appellate Authority due to deadline overrun.', 'ESCALATION', true);
