CREATE TABLE IF NOT EXISTS st_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(30) NOT NULL,
    nickname VARCHAR(100) DEFAULT '',
    avatar_url VARCHAR(500) DEFAULT '',
    password_hash VARCHAR(200) NOT NULL,
    current_kitchen_id BIGINT DEFAULT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_st_user_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS st_user_identity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    provider VARCHAR(30) NOT NULL,
    openid VARCHAR(120) NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_st_identity_provider_openid (provider, openid),
    INDEX idx_st_identity_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方身份绑定表';

CREATE TABLE IF NOT EXISTS st_kitchen (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    owner_user_id BIGINT NOT NULL,
    name VARCHAR(60) NOT NULL,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_st_kitchen_owner (owner_user_id),
    INDEX idx_st_kitchen_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='厨房表';

CREATE TABLE IF NOT EXISTS st_kitchen_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    kitchen_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'member',
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_st_kitchen_member (kitchen_id, user_id),
    INDEX idx_st_kitchen_member_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='厨房成员表';

CREATE TABLE IF NOT EXISTS st_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    kitchen_id BIGINT NOT NULL,
    name VARCHAR(60) NOT NULL,
    description VARCHAR(300) DEFAULT '',
    sort INT DEFAULT 0,
    color VARCHAR(20) DEFAULT '#2f8b57',
    enabled TINYINT(1) DEFAULT 1,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_st_category_kitchen (kitchen_id),
    INDEX idx_st_category_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱分类表';

CREATE TABLE IF NOT EXISTS st_recipe (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    kitchen_id BIGINT NOT NULL,
    category_id BIGINT DEFAULT NULL,
    name VARCHAR(100) NOT NULL,
    summary TEXT,
    image VARCHAR(500) DEFAULT '',
    image_cloud_path VARCHAR(500) DEFAULT '',
    real_image VARCHAR(500) DEFAULT '',
    real_image_cloud_path VARCHAR(500) DEFAULT '',
    real_image_thumb VARCHAR(500) DEFAULT '',
    real_image_thumb_cloud_path VARCHAR(500) DEFAULT '',
    stars INT DEFAULT 5,
    cook_time VARCHAR(50) DEFAULT '',
    difficulty VARCHAR(50) DEFAULT '',
    servings VARCHAR(50) DEFAULT '',
    poster_title VARCHAR(100) DEFAULT '',
    poster_author VARCHAR(100) DEFAULT '',
    poster_note VARCHAR(300) DEFAULT '',
    tags_json TEXT,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_st_recipe_kitchen (kitchen_id),
    INDEX idx_st_recipe_category (category_id),
    INDEX idx_st_recipe_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱表';

CREATE TABLE IF NOT EXISTS st_recipe_ingredient (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recipe_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    amount VARCHAR(100) DEFAULT '',
    note VARCHAR(200) DEFAULT '',
    poster_label VARCHAR(100) DEFAULT '',
    sort INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_st_recipe_ingredient_recipe (recipe_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱用料表';

CREATE TABLE IF NOT EXISTS st_recipe_step (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recipe_id BIGINT NOT NULL,
    title VARCHAR(100) DEFAULT '',
    description TEXT,
    tips VARCHAR(300) DEFAULT '',
    poster_text VARCHAR(500) DEFAULT '',
    sort INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_st_recipe_step_recipe (recipe_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜谱步骤表';

CREATE TABLE IF NOT EXISTS st_user_recipe_state (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    kitchen_id BIGINT NOT NULL,
    favorite_recipe_ids_json TEXT,
    recent_recipe_ids_json TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_st_user_recipe_state (user_id, kitchen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户菜谱状态表';

CREATE TABLE IF NOT EXISTS st_date_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    kitchen_id BIGINT NOT NULL,
    plan_date DATE NOT NULL,
    recipe_id BIGINT NOT NULL,
    sort INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_st_date_plan_recipe (kitchen_id, plan_date, recipe_id),
    INDEX idx_st_date_plan_kitchen_date (kitchen_id, plan_date),
    INDEX idx_st_date_plan_recipe (recipe_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日菜单表';

CREATE TABLE IF NOT EXISTS st_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    kitchen_id BIGINT DEFAULT NULL,
    kitchen_name VARCHAR(60) DEFAULT '',
    content VARCHAR(500) NOT NULL,
    contact VARCHAR(100) DEFAULT '',
    status VARCHAR(20) DEFAULT 'new',
    reply VARCHAR(500) DEFAULT '',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_st_feedback_status (status),
    INDEX idx_st_feedback_kitchen (kitchen_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意见反馈表';

CREATE TABLE IF NOT EXISTS st_file_resource (
    id VARCHAR(64) PRIMARY KEY,
    url VARCHAR(500) NOT NULL,
    storage_path VARCHAR(800) NOT NULL,
    original_name VARCHAR(255) DEFAULT '',
    content_type VARCHAR(100) DEFAULT '',
    size BIGINT DEFAULT 0,
    module VARCHAR(60) DEFAULT 'kitchen',
    storage_type VARCHAR(30) DEFAULT 'local',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_st_file_module (module)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件资源表';
