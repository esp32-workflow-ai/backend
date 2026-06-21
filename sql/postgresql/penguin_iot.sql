-- 多功能桌面终端小帮手 - PostgreSQL + TimescaleDB 初始化脚本
-- 规则说明：
--   penguin_iot_task_rule      代办事项自定义提醒规则（ESP32 触发震动/闪灯等）
--   penguin_iot_notification_rule  手机通知转发规则（配合手机 APP，暂未实现）
-- 已移除：penguin_iot_sensor_record / penguin_iot_reminder / penguin_iot_memo / penguin_iot_forward_rule

CREATE EXTENSION IF NOT EXISTS timescaledb;

-- =====================================
-- 设备配置表
-- =====================================
CREATE SEQUENCE IF NOT EXISTS penguin_iot_device_config_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE IF NOT EXISTS penguin_iot_device_config (
  id                  bigint NOT NULL DEFAULT nextval('penguin_iot_device_config_seq'),
  device_id           varchar(64) NOT NULL,
  user_id             bigint NOT NULL,
  name                varchar(128) NOT NULL DEFAULT '',
  firmware_version    varchar(32),
  sitting_alert_min   integer NOT NULL DEFAULT 45,
  sitting_reset_min   integer NOT NULL DEFAULT 5,
  oled_brightness     integer NOT NULL DEFAULT 180,
  polling_interval_ms integer NOT NULL DEFAULT 5000,
  dnd_enabled         boolean NOT NULL DEFAULT false,
  dnd_start_time      varchar(5) NOT NULL DEFAULT '23:00',
  dnd_end_time        varchar(5) NOT NULL DEFAULT '08:00',
  sitting_config_json text,
  vibrate_level       integer NOT NULL DEFAULT 2,
  light_auto_oled     smallint NOT NULL DEFAULT 1,
  online_status       smallint NOT NULL DEFAULT 0,
  last_heartbeat_time timestamp,
  ip_address          varchar(64),
  remark              varchar(256),
  creator             varchar(64) DEFAULT '',
  create_time         timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater             varchar(64) DEFAULT '',
  update_time         timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted             smallint NOT NULL DEFAULT 0,
  tenant_id           bigint NOT NULL DEFAULT 0,
  CONSTRAINT pk_penguin_iot_device_config PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_device_config_device_id ON penguin_iot_device_config (device_id);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_device_config_user_id ON penguin_iot_device_config (user_id);
COMMENT ON TABLE penguin_iot_device_config IS '桌面终端配置表';
ALTER TABLE penguin_iot_device_config ADD COLUMN IF NOT EXISTS polling_interval_ms integer NOT NULL DEFAULT 5000;
ALTER TABLE penguin_iot_device_config ADD COLUMN IF NOT EXISTS dnd_enabled boolean NOT NULL DEFAULT false;
ALTER TABLE penguin_iot_device_config ADD COLUMN IF NOT EXISTS dnd_start_time varchar(5) NOT NULL DEFAULT '23:00';
ALTER TABLE penguin_iot_device_config ADD COLUMN IF NOT EXISTS dnd_end_time varchar(5) NOT NULL DEFAULT '08:00';
ALTER TABLE penguin_iot_device_config ADD COLUMN IF NOT EXISTS sitting_config_json text;
COMMENT ON COLUMN penguin_iot_device_config.sitting_config_json IS '久坐提醒复杂配置 JSON';

-- =====================================
-- 代办事项自定义提醒规则表
-- ESP32 满足规则条件后执行震动/LED/OLED 提醒
-- =====================================
CREATE SEQUENCE IF NOT EXISTS penguin_iot_task_rule_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE IF NOT EXISTS penguin_iot_task_rule (
  id                   bigint NOT NULL DEFAULT nextval('penguin_iot_task_rule_seq'),
  user_id              bigint NOT NULL,
  device_id            varchar(64) NOT NULL,
  name                 varchar(128) NOT NULL,
  type                 smallint NOT NULL,                   -- 1=久坐 2=喝水 3=休息 4=自定义
  status               smallint NOT NULL DEFAULT 1,         -- 0=禁用 1=启用
  cron_expr            varchar(64),                         -- Cron 表达式（可选）
  trigger_minutes      integer,                             -- 触发间隔（分钟）
  repeat_type          varchar(32) DEFAULT 'daily',         -- daily/weekdays/weekends/custom
  light_threshold_low  integer,
  light_threshold_high integer,
  repeat_days          varchar(32),
  one_time_at          timestamp,
  active_start_time    time,
  active_end_time      time,
  action_vibrate       smallint NOT NULL DEFAULT 1,         -- 0=关 1=开
  action_vibrate_ms    integer DEFAULT 500,
  action_buzzer        smallint NOT NULL DEFAULT 0,         -- 0=关 1=开
  action_oled          smallint NOT NULL DEFAULT 1,         -- 0=关 1=开
  action_oled_msg      varchar(128),
  action_led_color     varchar(16),
  remark               varchar(256),
  creator              varchar(64) DEFAULT '',
  create_time          timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater              varchar(64) DEFAULT '',
  update_time          timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted              smallint NOT NULL DEFAULT 0,
  tenant_id            bigint NOT NULL DEFAULT 0,
  CONSTRAINT pk_penguin_iot_task_rule PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_task_rule_user_id ON penguin_iot_task_rule (user_id);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_task_rule_device_id ON penguin_iot_task_rule (device_id);
COMMENT ON TABLE penguin_iot_task_rule IS '代办事项自定义提醒规则表';

-- =====================================
-- 提醒触发日志表
-- =====================================
CREATE SEQUENCE IF NOT EXISTS penguin_iot_reminder_log_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE IF NOT EXISTS penguin_iot_reminder_log (
  id              bigint NOT NULL DEFAULT nextval('penguin_iot_reminder_log_seq'),
  tenant_id       bigint NOT NULL DEFAULT 0,
  rule_id         bigint,                                   -- 关联 penguin_iot_task_rule.id
  user_id         bigint NOT NULL,
  device_id       varchar(64),
  type            smallint,
  reminder_title  varchar(128),
  reminder_type   varchar(32),
  content         varchar(256),
  triggered_at    timestamp DEFAULT CURRENT_TIMESTAMP,
  acknowledged_at timestamp,
  status          varchar(16) NOT NULL DEFAULT '0',
  creator         varchar(64) DEFAULT '',
  create_time     timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater         varchar(64) DEFAULT '',
  update_time     timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted         smallint NOT NULL DEFAULT 0,
  CONSTRAINT pk_penguin_iot_reminder_log PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_reminder_log_user_time ON penguin_iot_reminder_log (user_id, triggered_at DESC);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_reminder_log_device_id ON penguin_iot_reminder_log (device_id);
COMMENT ON TABLE penguin_iot_reminder_log IS '提醒触发日志表';

-- =====================================
-- 手机通知转发规则表（暂未实现，供后续使用）
-- 手机 APP 满足规则条件（包名/标题/发件人等）则推送到 ESP32
-- =====================================
CREATE SEQUENCE IF NOT EXISTS penguin_iot_notification_rule_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE IF NOT EXISTS penguin_iot_notification_rule (
  id              bigint NOT NULL DEFAULT nextval('penguin_iot_notification_rule_seq'),
  user_id         bigint NOT NULL,
  device_id       varchar(64),
  name            varchar(128) NOT NULL,
  status          smallint NOT NULL DEFAULT 1,
  app_name        varchar(64),
  app_package     varchar(128),
  keyword         varchar(256),
  title_filter    varchar(256),
  subtitle_filter varchar(256),
  sender          varchar(128),
  action_vibrate  smallint NOT NULL DEFAULT 1,
  action_oled_msg varchar(128),
  action_led_color varchar(16),
  priority        integer NOT NULL DEFAULT 0,
  creator         varchar(64) DEFAULT '',
  create_time     timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater         varchar(64) DEFAULT '',
  update_time     timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted         smallint NOT NULL DEFAULT 0,
  tenant_id       bigint NOT NULL DEFAULT 0,
  CONSTRAINT pk_penguin_iot_notification_rule PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_notification_rule_user_id ON penguin_iot_notification_rule (user_id);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_notification_rule_device_id ON penguin_iot_notification_rule (device_id);
COMMENT ON TABLE penguin_iot_notification_rule IS '手机通知转发规则表（暂未实现）';
ALTER TABLE penguin_iot_notification_rule ADD COLUMN IF NOT EXISTS device_id varchar(64);
ALTER TABLE penguin_iot_notification_rule ADD COLUMN IF NOT EXISTS action_oled smallint NOT NULL DEFAULT 1;
ALTER TABLE penguin_iot_notification_rule ADD COLUMN IF NOT EXISTS remark varchar(256);
ALTER TABLE penguin_iot_notification_rule ADD COLUMN IF NOT EXISTS tenant_id bigint NOT NULL DEFAULT 0;

-- =====================================
-- 桌面终端每日统计表
-- =====================================
CREATE SEQUENCE IF NOT EXISTS penguin_iot_terminal_stats_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE IF NOT EXISTS penguin_iot_terminal_stats (
  id                bigint NOT NULL DEFAULT nextval('penguin_iot_terminal_stats_seq'),
  user_id           bigint NOT NULL,
  device_id         varchar(64) NOT NULL,
  stat_date         date NOT NULL,
  sitting_total_min integer NOT NULL DEFAULT 0,
  sitting_count     integer NOT NULL DEFAULT 0,
  active_total_min  integer NOT NULL DEFAULT 0,
  reminder_total    integer NOT NULL DEFAULT 0,
  reminder_acked    integer NOT NULL DEFAULT 0,
  avg_light         integer,
  min_light         integer,
  max_light         integer,
  online_min        integer NOT NULL DEFAULT 0,
  creator           varchar(64) DEFAULT '',
  create_time       timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater           varchar(64) DEFAULT '',
  update_time       timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  deleted           smallint NOT NULL DEFAULT 0,
  CONSTRAINT pk_penguin_iot_terminal_stats PRIMARY KEY (id)
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_penguin_iot_terminal_stats_device_date ON penguin_iot_terminal_stats (device_id, stat_date);
CREATE INDEX IF NOT EXISTS idx_penguin_iot_terminal_stats_user_date ON penguin_iot_terminal_stats (user_id, stat_date DESC);
COMMENT ON TABLE penguin_iot_terminal_stats IS '桌面终端每日统计表';

-- product_property_1 和 device_message 由芋道 IoT 模块（IotDevicePropertyMapper）自动创建和管理，
-- 不在此处定义，避免与芋道 IoT 模块的 schema 同步逻辑冲突。
