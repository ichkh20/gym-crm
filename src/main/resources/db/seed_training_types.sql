INSERT INTO training_types (typename) VALUES
    ('Fitness'),
    ('Yoga'),
    ('Cardio'),
    ('Strength')
ON CONFLICT (typename) DO NOTHING;
