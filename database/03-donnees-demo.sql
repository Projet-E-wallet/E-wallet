-- Donnees de demo. A executer apres 00-tables.sql, sur une base vide.
-- Les pourcentages sont des fractions : 0.025 = 2,5 %

insert into currencies (code, name) values
('XAF','Franc CFA'), ('USD','Dollar'),
('EUR','Euro'), ('NGN','Naira');

insert into users (full_name, email, password_hash, role, country) values
('Awa Test','awa@demo.cm','A_REMPLACER','CLIENT','Cameroun'),
('John Test','john@demo.cm','A_REMPLACER','CLIENT','Nigeria'),
('Boutique Test','boutique@demo.cm','A_REMPLACER','MERCHANT','Cameroun'),
('Admin Test','admin@demo.cm','A_REMPLACER','ADMIN','Cameroun');

insert into wallets (user_id, currency_code, balance)
select u.id, v.code, v.balance
from (values
  ('awa@demo.cm','XAF',500000),
  ('awa@demo.cm','EUR',100),
  ('john@demo.cm','USD',200),
  ('john@demo.cm','NGN',150000),
  ('boutique@demo.cm','XAF',0)
) as v(email, code, balance)
join users u on u.email = v.email;

with d(code, xaf) as (values
  ('XAF',1.0), ('USD',600), ('EUR',655.957), ('NGN',0.4))
insert into exchange_rates (from_currency, to_currency, rate)
select a.code, b.code, round(a.xaf / b.xaf, 8)
from d a cross join d b
where a.code <> b.code;

insert into settings (name, value) values
('fee_percent', 0.025),
('fee_fixed_xaf', 100),
('tax_percent', 0.1925),
('commission_percent', 0.01);

insert into transactions (sender_id, receiver_id, source_currency,
  target_currency, amount, fee, tax, total_paid, received_amount,
  type, rate, commission, request_id)
select s.id, r.id, 'XAF', 'USD', 10000, 350, 67.38, 10417.38, 16.67,
  'TRANSFER', 0.00166667, 0, gen_random_uuid()
from users s, users r
where s.email = 'awa@demo.cm' and r.email = 'john@demo.cm';
