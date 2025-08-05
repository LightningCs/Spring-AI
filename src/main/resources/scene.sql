-- auto-generated definition
create table if not exists scene
(
    conversation_id bigint unsigned   not null comment '会话id',
    scene           json              not null comment '场景',
    category        json              not null comment '大类',
    is_punishment   tinyint default 0 not null comment '是否涉及行政处理(1: 涉及; 0: 不涉及)',
    is_electric     tinyint default 0 not null comment '是否涉及外市电高压(1: 涉及; 0: 不涉及)',
    longitude       double            null comment '经度',
    dimension       double            null comment '纬度'
);

