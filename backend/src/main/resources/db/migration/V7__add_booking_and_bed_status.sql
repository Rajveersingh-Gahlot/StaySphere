-- Add availability status to existing beds

ALTER TABLE beds
ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE';

ALTER TABLE beds
ADD CONSTRAINT chk_beds_status
CHECK (
    status IN (
        'AVAILABLE',
        'RESERVED',
        'BOOKED',
        'OCCUPIED'
    )
);


-- Create bookings table

CREATE TABLE bookings (

    id UUID PRIMARY KEY,

    tenant_id UUID NOT NULL,

    bed_id UUID NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    requested_move_in_date DATE NOT NULL,

    agreed_monthly_rent NUMERIC(12, 2),

    approved_at TIMESTAMP(6),

    reservation_expires_at TIMESTAMP(6),

    confirmed_at TIMESTAMP(6),

    created_at TIMESTAMP(6) NOT NULL,

    updated_at TIMESTAMP(6) NOT NULL,

    CONSTRAINT fk_bookings_tenant
        FOREIGN KEY (tenant_id)
        REFERENCES users(id),

    CONSTRAINT fk_bookings_bed
        FOREIGN KEY (bed_id)
        REFERENCES beds(id),

    CONSTRAINT chk_bookings_status
        CHECK (
            status IN (
                'PENDING',
                'APPROVED',
                'REJECTED',
                'CONFIRMED',
                'CANCELLED',
                'EXPIRED',
                'COMPLETED',
                'NO_SHOW'
            )
        ),

    CONSTRAINT chk_bookings_monthly_rent
        CHECK (
            agreed_monthly_rent IS NULL
            OR agreed_monthly_rent BETWEEN 1000 AND 100000
        ),

    CONSTRAINT chk_bookings_reservation_details
        CHECK (
            status NOT IN (
                'APPROVED',
                'CONFIRMED',
                'EXPIRED',
                'COMPLETED',
                'NO_SHOW'
            )
            OR (
                agreed_monthly_rent IS NOT NULL
                AND approved_at IS NOT NULL
                AND reservation_expires_at IS NOT NULL
                AND reservation_expires_at > approved_at
            )
        ),

    CONSTRAINT chk_bookings_confirmation
        CHECK (
            status NOT IN (
                'CONFIRMED',
                'COMPLETED',
                'NO_SHOW'
            )
            OR (
                confirmed_at IS NOT NULL
                AND confirmed_at >= approved_at
                AND confirmed_at < reservation_expires_at
            )
        )
);


-- Indexes for regular booking queries

CREATE INDEX idx_bookings_tenant_id
ON bookings(tenant_id);

CREATE INDEX idx_bookings_bed_id
ON bookings(bed_id);

CREATE INDEX idx_bookings_status
ON bookings(status);

CREATE INDEX idx_beds_status
ON beds(status);


-- Index for finding expired reservations

CREATE INDEX idx_bookings_reservation_expiry
ON bookings(reservation_expires_at)
WHERE status = 'APPROVED';


-- Prevent multiple active allocations for one bed

CREATE UNIQUE INDEX uq_bookings_active_bed
ON bookings(bed_id)
WHERE status IN ('APPROVED', 'CONFIRMED');


-- Prevent a tenant from holding multiple active allocations

CREATE UNIQUE INDEX uq_bookings_active_tenant
ON bookings(tenant_id)
WHERE status IN ('APPROVED', 'CONFIRMED');


-- Prevent duplicate ongoing requests for the same bed

CREATE UNIQUE INDEX uq_bookings_tenant_bed_active
ON bookings(tenant_id, bed_id)
WHERE status IN ('PENDING', 'APPROVED', 'CONFIRMED');