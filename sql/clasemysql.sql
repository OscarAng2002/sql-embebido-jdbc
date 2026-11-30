-- MYSQL 8.0.16 o superior (necesario para hacer cumplir CHECK).
-- ATENCION: como el original, ELIMINA TODA la base bd2 y la vuelve a crear.
-- Usar exclusivamente para ejercicios. Requiere permisos DROP y CREATE de base.
-- InnoDB garantiza el soporte de las claves foraneas.
-- INT(4) era ancho de visualizacion, no un limite de cuatro digitos; se usa INT.
drop database if exists bd2;
create database bd2;
use bd2;

create table proveedor(
codpro varchar(3) not null primary key,
nompro varchar(30) not null,
status int,
ciudad varchar(15),
check(status>=1 and status<=10)
) ENGINE=InnoDB;
create table pieza(
codpie varchar(3) not null primary key,
nompie varchar(10) not null,
color varchar(10),
peso float,
ciudad varchar(15),
check(peso>0 and peso<=100)
) ENGINE=InnoDB;

create table proyecto(
codpj varchar(3) not null primary key,
nompj varchar(20) not null,
ciudad varchar(15)
) ENGINE=InnoDB;

create table ventas(
codpro varchar(3),
codpie varchar(3),
codpj varchar(3),
cantidad int,
fecha datetime default current_timestamp,
primary key(codpro, codpie, codpj),
foreign key(codpro) references proveedor(codpro),
foreign key(codpie) references pieza(codpie),
foreign key(codpj) references proyecto(codpj)
) ENGINE=InnoDB;

START TRANSACTION;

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


insert into ventas values('S1','P1','J2',100,'2000-12-25 13:15:02');
insert into ventas values('S1','P1','J3',500,'2000-01-30 13:15:02');
insert into ventas values('S1','P2','J1',200,'2000-02-02 13:15:02');
insert into ventas values('S2','P2','J2',15,'2000-05-25 13:15:02');
insert into ventas values('S4','P2','J3',1700,'2000-12-14 13:15:02');
insert into ventas values('S1','P3','J1',800,'2000-01-12 13:15:02');
insert into ventas values('S5','P3','J2',30,'2000-12-10 13:15:02');
insert into ventas values('S1','P4','J1',10,'2000-11-25 13:15:02');
insert into ventas values('S1','P4','J3',250,'2000-05-12 13:15:02');
insert into ventas values('S2','P5','J2',300,'2000-08-10 13:15:02');
insert into ventas values('S2','P2','J1',4500,'2000-07-25 13:15:02');
insert into ventas values('S3','P1','J1',90,'2000-07-01 13:15:02');
insert into ventas values('S3','P2','J1',190,'2000-05-30 13:15:02');
insert into ventas values('S3','P5','J3',20,'2000-06-26 13:15:02');
insert into ventas values('S4','P5','J1',15,'2000-04-14 13:15:02');
insert into ventas values('S4','P3','J1',100,'2000-09-22 13:15:02');
insert into ventas values('S4','P1','J3',1500,'2000-08-21 13:15:02');
insert into ventas values('S1','P1','J1',150,'2000-02-28 13:15:02');
insert into ventas values('S1','P4','J4',290,'2000-01-02 13:15:02');
insert into ventas values('S1','P2','J4',1750,'2000-12-13 13:15:02');

COMMIT;

SELECT nompro, ciudad 
from proveedor
where status < 3 ;

SELECT nompie, peso, ciudad
from pieza 
where ciudad like '%O';

SELECT cantidad, codpj, fecha 
from ventas 
where cantidad between 100 and 500 ;

select codpro, nompro,cantidad, fecha
from proveedor inner join ventas
using (codpro);



-- el proveedo jose fernandez es nuestro principal proveedor
-- por lo que necesitamos obtener todas las ventas de los demas proveedores por abajo del promedio 
-- de ventas de nuestro principal porveedor  

SELECT ventas.*, nompro
FROM ventas
INNER JOIN proveedor USING (codpro)
WHERE nompro <> 'Jose Fernandez'
  AND cantidad < (
      SELECT AVG(cantidad)
      FROM ventas
      INNER JOIN proveedor USING (codpro)
      WHERE nompro = 'Jose Fernandez'
  );
  
-- obtener el total de ventas mensuales de todos los proyectos vendidos 
select codpj,nompj, month(fecha) as mes, sum(cantidad) as total_ventas
from ventas inner join proyecto using (codpj)
group by codpj, mes
order by codpj, mes;
  

  
  
  


