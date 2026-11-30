-- POSTGRESQL: ejecutar en una base y esquema existentes con permisos CREATE.
-- Las tablas proveedor, pieza, proyecto y ventas deben estar ausentes.
-- Se conserva DATE: almacena solo la fecha, sin la hora de las cadenas originales.
-- No elimina tablas preexistentes. Para repetir, usar un esquema nuevo/vacio.
-- La transaccion evita una carga parcial si alguna sentencia falla.
BEGIN;

create table proveedor(
codpro varchar(3) not null primary key,
nompro varchar(30) not null,
status int,
ciudad varchar(15),
check(status>=1 and status<=10)
);
create table pieza(
codpie varchar(3) not null primary key,
nompie varchar(10) not null,
color varchar(10),
peso float,
ciudad varchar(15),
check(peso>0 and peso<=100)
);

create table proyecto(
codpj varchar(3) not null primary key,
nompj varchar(20) not null,
ciudad varchar(15)
);

create table ventas(
codpro varchar(3),
codpie varchar(3),
codpj varchar(3),
cantidad integer,
fecha date,
primary key(codpro, codpie, codpj),
foreign key(codpro) references proveedor(codpro),
foreign key(codpie) references pieza(codpie),
foreign key(codpj) references proyecto(codpj)
);

insert into proveedor values('S1','Jose Fernandez',2,'Chilpancingo');
insert into proveedor values('S2','Manuel Vidal',1,'Iguala');
insert into proveedor values('S3','Luisa Gomez',3,'Acapulco');
insert into proveedor values('S4','Pedro Sanchez',4,'Taxco');
insert into proveedor values('S5','Maria Reyes',5,'Zihuatanejo');


insert into pieza values('P1','Tuerca','Gris',2.5,'Acapulco');
insert into pieza values('P2','Tornillo','Rojo',1.25,'Chilpancingo');
insert into pieza values('P3','Arandela','Blanco',3,'Taxco');
insert into pieza values('P4','Clavo','Gris',5.5,'Iguala');
insert into pieza values('P5','Alcayata','Blanco',10,'Zihuatanejo');


insert into proyecto values('J1','Proyecto1','Chilpancingo');
insert into proyecto values('J2','Proyecto2','Chilpancingo');
insert into proyecto values('J3','Proyecto3','Acapulco');
insert into proyecto values('J4','Proyecto4','Taxco');


insert into ventas values('S1','P1','J2',100,DATE '2000-12-25');
insert into ventas values('S1','P1','J3',500,DATE '2000-01-30');
insert into ventas values('S1','P2','J1',200,DATE '2000-02-02');
insert into ventas values('S2','P2','J2',15,DATE '2000-05-25');
insert into ventas values('S4','P2','J3',1700,DATE '2000-12-14');
insert into ventas values('S1','P3','J1',800,DATE '2000-01-12');
insert into ventas values('S5','P3','J2',30,DATE '2000-12-10');
insert into ventas values('S1','P4','J1',10,DATE '2000-11-25');
insert into ventas values('S1','P4','J3',250,DATE '2000-05-12');
insert into ventas values('S2','P5','J2',300,DATE '2000-08-10');
insert into ventas values('S2','P2','J1',4500,DATE '2000-07-25');
insert into ventas values('S3','P1','J1',90,DATE '2000-07-01');
insert into ventas values('S3','P2','J1',190,DATE '2000-05-30');
insert into ventas values('S3','P5','J3',20,DATE '2000-06-26');
insert into ventas values('S4','P5','J1',15,DATE '2000-04-14');
insert into ventas values('S4','P3','J1',100,DATE '2000-09-22');
insert into ventas values('S4','P1','J3',1500,DATE '2000-08-21');
insert into ventas values('S1','P1','J1',150,DATE '2000-02-28');
insert into ventas values('S1','P4','J4',290,DATE '2000-01-02');
insert into ventas values('S1','P2','J4',1750,DATE '2000-12-13');

COMMIT;