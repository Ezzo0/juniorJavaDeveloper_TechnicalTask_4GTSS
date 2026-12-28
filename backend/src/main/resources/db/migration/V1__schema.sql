CREATE TABLE operators (
            id          INT PRIMARY KEY,
            code        VARCHAR(20) NOT NULL UNIQUE,
            name        VARCHAR(50) NOT NULL,
            range_start VARCHAR(11) NOT NULL,
            range_end   VARCHAR(11) NOT NULL
);

CREATE TABLE porting_requests (
            id            BIGINT AUTO_INCREMENT PRIMARY KEY,
            phone_number  VARCHAR(11) NOT NULL,
            donor_id      INT NOT NULL,
            recipient_id  INT NOT NULL,
            status        VARCHAR(10) NOT NULL,
            created_at    DATETIME(6) NOT NULL,
            updated_at    DATETIME(6) NOT NULL,
            version       BIGINT NOT NULL DEFAULT 0,
            -- non-null only while pending, so the unique key allows one pending row
            pending_phone VARCHAR(11) AS (IF(status = 'PENDING', phone_number, NULL)) STORED,
            UNIQUE KEY uq_one_pending (pending_phone),
            KEY idx_status_created (status, created_at),
            FOREIGN KEY (donor_id) REFERENCES operators(id),
            FOREIGN KEY (recipient_id) REFERENCES operators(id)
);

-- only numbers that have moved at least once
CREATE TABLE ported_numbers (
            phone_number        VARCHAR(11) PRIMARY KEY,
            current_operator_id INT NOT NULL,
            updated_at          DATETIME(6) NOT NULL,
            FOREIGN KEY (current_operator_id) REFERENCES operators(id)
);


-- CREATE TABLE porting_requests (
--                                   id            BIGINT AUTO_INCREMENT PRIMARY KEY,
--                                   phone_number  VARCHAR(11) NOT NULL,
--                                   donor_id      INT NOT NULL,
--                                   recipient_id  INT NOT NULL,
--                                   status        VARCHAR(10) NOT NULL,
--                                   created_at    DATETIME(6) NOT NULL,
--                                   updated_at    DATETIME(6) NOT NULL,
--                                   version       BIGINT NOT NULL DEFAULT 0,
--                                   pending_phone VARCHAR(11) AS (IF(status = 'PENDING', phone_number, NULL)) STORED,
--                                   UNIQUE KEY uq_one_pending (pending_phone),
--                                   KEY idx_status_created (status, created_at),
--                                   CONSTRAINT fk_request_donor
--                                       FOREIGN KEY (donor_id) REFERENCES operators(id),
--                                   CONSTRAINT fk_request_recipient
--                                       FOREIGN KEY (recipient_id) REFERENCES operators(id)
-- );