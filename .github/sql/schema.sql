SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `greenhouse`;

CREATE TABLE `greenhouse` (
                              `greenhouse_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                              `member_id`	BIGINT	NULL,
                              `greenhouse_name`	VARCHAR(100)	NULL,
                              `created_at`	DATETIME	NULL,
                              `greenhouse_type`	VARCHAR(30)	NULL,
                              `cover_type`	VARCHAR(30)	NULL,
                              `building_count`	INT	NULL,
                              `side_height`	DECIMAL(6,2)	NULL,
                              `width`	DECIMAL(8,2)	NULL,
                              `length`	DECIMAL(8,2)	NULL,
                              `registered_area`	DECIMAL(12,2)	NULL,
                              `medium_type`	VARCHAR(30)	NULL,
                              `greenhouse_image_url`	VARCHAR(500)	NULL,
                              `updated_at`	DATETIME	NULL,
                              `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `crop_stage_standard`;

CREATE TABLE `crop_stage_standard` (
                                       `standard_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                                       `crop_id`	BIGINT	NULL,
                                       `created_at`	DATETIME	NULL,
                                       `growth_stage`	VARCHAR(30)	NULL,
                                       `stage_duration_days`	INT	NULL,
                                       `stage_order`	INT	NULL,
                                       `day_temp_min`	DECIMAL(5,2)	NULL,
                                       `day_temp_max`	DECIMAL(5,2)	NULL,
                                       `night_temp_min`	DECIMAL(5,2)	NULL,
                                       `night_temp_max`	DECIMAL(5,2)	NULL,
                                       `humidity_min`	DECIMAL(5,2)	NULL,
                                       `humidity_max`	DECIMAL(5,2)	NULL,
                                       `co2_min`	DECIMAL(8,2)	NULL,
                                       `co2_max`	DECIMAL(8,2)	NULL,
                                       `radiation_min`	DECIMAL(10,2)	NULL,
                                       `radiation_max`	DECIMAL(10,2)	NULL,
                                       `light_min`	DECIMAL(10,2)	NULL,
                                       `light_max`	DECIMAL(10,2)	NULL,
                                       `soil_temp_min`	DECIMAL(5,2)	NULL,
                                       `soil_temp_max`	DECIMAL(5,2)	NULL,
                                       `soil_moisture_min`	DECIMAL(5,2)	NULL,
                                       `soil_moisture_max`	DECIMAL(5,2)	NULL,
                                       `soil_ec_min`	DECIMAL(8,3)	NULL,
                                       `soil_ec_max`	DECIMAL(8,3)	NULL,
                                       `soil_ph_min`	DECIMAL(4,2)	NULL,
                                       `soil_ph_max`	DECIMAL(4,2)	NULL,
                                       `updated_at`	DATETIME	NULL,
                                       `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `cultivation_diary_task`;

CREATE TABLE `cultivation_diary_task` (
                                          `task_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                                          `diary_id`	BIGINT	NULL,
                                          `task_type`	VARCHAR(30)	NULL,
                                          `task_name`	VARCHAR(100)	NULL,
                                          `task_time`	DATETIME	NULL,
                                          `task_status`	VARCHAR(20)	NULL,
                                          `task_content`	TEXT	NULL,
                                          `created_at`	DATETIME	NULL,
                                          `updated_at`	DATETIME	NULL,
                                          `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `greenhouse_environment_history`;

CREATE TABLE `greenhouse_environment_history` (
                                                  `environment_history_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                                                  `plan_id`	BIGINT	NULL,
                                                  `measured_at`	DATETIME	NULL,
                                                  `temperature`	DECIMAL(5,2)	NULL,
                                                  `humidity`	DECIMAL(5,2)	NULL,
                                                  `co2`	DECIMAL(8,2)	NULL,
                                                  `radiation`	DECIMAL(10,2)	NULL,
                                                  `light`	DECIMAL(10,2)	NULL,
                                                  `soil_temperature`	DECIMAL(5,2)	NULL,
                                                  `soil_moisture`	DECIMAL(5,2)	NULL,
                                                  `soil_ec`	DECIMAL(8,3)	NULL,
                                                  `soil_ph`	DECIMAL(4,2)	NULL,
                                                  `updated_at`	DATETIME	NULL,
                                                  `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `cultivation_diary`;

CREATE TABLE `cultivation_diary` (
                                     `diary_id`	BIGINT	NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                     `plan_id`	BIGINT	NULL,
                                     `worked_at`	DATETIME	NULL,
                                     `created_at`	DATETIME	NULL,
                                     `growth_stage`	VARCHAR(30)	NULL,
                                     `updated_at`	DATETIME	NULL,
                                     `stage_change_reason`	TEXT	NULL,
                                     `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `cultivation_plan`;

CREATE TABLE `cultivation_plan` (
                                    `plan_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                                    `greenhouse_id`	BIGINT	NULL,
                                    `member_id`	BIGINT	NULL,
                                    `standard_id`	BIGINT	NULL,
                                    `plan_name`	VARCHAR(100)	NULL,
                                    `plan_status`	VARCHAR(20)	NULL,
                                    `planned_start_date`	DATETIME	NULL,
                                    `planned_end_date`	DATETIME	NULL,
                                    `created_at`	DATETIME	NULL,
                                    `actual_start_date`	DATETIME	NULL,
                                    `actual_end_date`	DATETIME	NULL,
                                    `end_reason`	TEXT	NULL,
                                    `updated_at`	DATETIME	NULL,
                                    `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `greenhouse_issue`;

CREATE TABLE `greenhouse_issue` (
                                    `issue_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                                    `plan_id`	BIGINT	NULL,
                                    `issue_type`	VARCHAR(30)	NULL,
                                    `issue_message`	TEXT	NULL,
                                    `occurred_at`	DATETIME	NULL,
                                    `issue_status`	VARCHAR(20)	NULL,
                                    `issue_value`	DECIMAL(12,3)	NULL,
                                    `action_content`	TEXT	NULL,
                                    `action_completed_at`	DATETIME	NULL,
                                    `updated_at`	DATETIME	NULL,
                                    `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `crop`;

CREATE TABLE `crop` (
                        `crop_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                        `crop_name`	VARCHAR(100)	NULL,
                        `variety_name`	VARCHAR(100)	NULL,
                        `created_at`	DATETIME	NULL,
                        `updated_at`	DATETIME	NULL,
                        `deleted_at`	DATETIME	NULL
);

DROP TABLE IF EXISTS `farm_member`;

CREATE TABLE `farm_member` (
                               `member_id`	BIGINT	NOT NULL	AUTO_INCREMENT PRIMARY KEY,
                               `farm_name`	VARCHAR(100)	NULL,
                               `representative_name`	VARCHAR(50)	NULL,
                               `username`	VARCHAR(50)	NULL,
                               `password`	VARCHAR(255)	NULL,
                               `created_at`	DATETIME	NULL,
                               `phone_number`	VARCHAR(20)	NULL,
                               `email`	VARCHAR(255)	NULL,
                               `farm_address`	VARCHAR(255)	NULL,
                               `farm_address_detail`	VARCHAR(255)	NULL,
                               `main_crop`	VARCHAR(100)	NULL,
                               `farm_description`	TEXT	NULL,
                               `certified_at`	DATETIME	NULL,
                               `updated_at`	DATETIME	NULL,
                               `farm_business_number`	VARCHAR(20)	NULL,
                               `certification_status`	VARCHAR(20)	NULL,
                               `deleted_at`	DATETIME	NULL
);

ALTER TABLE `greenhouse` ADD CONSTRAINT `FK_farm_member_TO_greenhouse_1` FOREIGN KEY (
                                                                                      `member_id`
    )
    REFERENCES `farm_member` (
                              `member_id`
        );

ALTER TABLE `crop_stage_standard` ADD CONSTRAINT `FK_crop_TO_crop_stage_standard_1` FOREIGN KEY (
                                                                                                 `crop_id`
    )
    REFERENCES `crop` (
                       `crop_id`
        );

ALTER TABLE `cultivation_diary_task` ADD CONSTRAINT `FK_cultivation_diary_TO_cultivation_diary_task_1` FOREIGN KEY (
                                                                                                                    `diary_id`
    )
    REFERENCES `cultivation_diary` (
                                    `diary_id`
        );

ALTER TABLE `greenhouse_environment_history` ADD CONSTRAINT `FK_cultivation_plan_TO_greenhouse_environment_history_1` FOREIGN KEY (
                                                                                                                                   `plan_id`
    )
    REFERENCES `cultivation_plan` (
                                   `plan_id`
        );

ALTER TABLE `cultivation_diary` ADD CONSTRAINT `FK_cultivation_plan_TO_cultivation_diary_1` FOREIGN KEY (
                                                                                                         `plan_id`
    )
    REFERENCES `cultivation_plan` (
                                   `plan_id`
        );

ALTER TABLE `cultivation_plan` ADD CONSTRAINT `FK_greenhouse_TO_cultivation_plan_1` FOREIGN KEY (
                                                                                                 `greenhouse_id`
    )
    REFERENCES `greenhouse` (
                             `greenhouse_id`
        );

ALTER TABLE `cultivation_plan` ADD CONSTRAINT `FK_farm_member_TO_cultivation_plan_1` FOREIGN KEY (
                                                                                                  `member_id`
    )
    REFERENCES `farm_member` (
                              `member_id`
        );

ALTER TABLE `cultivation_plan` ADD CONSTRAINT `FK_crop_stage_standard_TO_cultivation_plan_1` FOREIGN KEY (
                                                                                                          `standard_id`
    )
    REFERENCES `crop_stage_standard` (
                                      `standard_id`
        );

ALTER TABLE `greenhouse_issue` ADD CONSTRAINT `FK_cultivation_plan_TO_greenhouse_issue_1` FOREIGN KEY (
                                                                                                       `plan_id`
    )
    REFERENCES `cultivation_plan` (
                                   `plan_id`
        );


SET FOREIGN_KEY_CHECKS = 1;