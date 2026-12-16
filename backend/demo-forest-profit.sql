-- Run only in the GreenLight demo database after registering the dedicated account.
BEGIN;
DO $demo$
DECLARE
    demo_phone constant text := '0800009090';
    demo_order constant text := 'demo-forest-profit-90-days';
    payment_id constant text := 'demo-forest-profit-payment';
    completed_at timestamptz := ((now() AT TIME ZONE 'Asia/Ho_Chi_Minh')::date - 90
        + time '09:00') AT TIME ZONE 'Asia/Ho_Chi_Minh';
    project_title text;
    pack_title text;
    balance_after bigint;
BEGIN
    PERFORM 1 FROM account
    WHERE phone = demo_phone AND name = 'Demo lợi nhuận khu rừng' AND role = 'user'
    FOR UPDATE;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Register the dedicated demo account 0800009090 first.';
    END IF;

    IF EXISTS (SELECT 1 FROM registration WHERE id = demo_order AND owner = demo_phone) THEN
        RAISE NOTICE 'The forest demo order already exists.';
        RETURN;
    END IF;

    SELECT p.title, g.title INTO STRICT project_title, pack_title
    FROM project p JOIN tree_pack g ON g.project_id = p.id
    WHERE p.id = 'lam-dong' AND g.id = 'lam-dong:one';

    UPDATE account SET balance = balance - 500000
    WHERE phone = demo_phone AND balance >= 500000
    RETURNING balance INTO balance_after;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'The demo wallet needs at least 500000 VND.';
    END IF;

    INSERT INTO registration(id,owner,project_id,project,tree,packs,package_count,count,total,status,created_at)
    VALUES (demo_order,demo_phone,'lam-dong',project_title,'Lim xanh',pack_title || ' × 5',1,5,500000,
            'COMPLETED',completed_at - interval '15 minutes');
    INSERT INTO registration_pack(registration_id,pack_id,title,quantity,trees_per_pack,unit_tree_price,discount)
    VALUES (demo_order,'lam-dong:one',pack_title,5,1,100000,0);
    INSERT INTO wallet_entry(id,registration_id,owner,kind,amount,balance,created_at)
    VALUES (payment_id,demo_order,demo_phone,'PAYMENT',-500000,balance_after,completed_at - interval '10 minutes');

    INSERT INTO registration_audit(registration_id,event,actor_name,status,wallet_entry_id,created_at)
    VALUES (demo_order,'CREATED','Demo lợi nhuận khu rừng','UNPAID',NULL,completed_at - interval '15 minutes'),
           (demo_order,'PAID','Demo lợi nhuận khu rừng','PENDING',payment_id,completed_at - interval '10 minutes'),
           (demo_order,'APPROVED','Admin demo','APPROVED',NULL,completed_at - interval '5 minutes'),
           (demo_order,'COMPLETED','Admin demo','COMPLETED',NULL,completed_at);
END
$demo$;
COMMIT;
