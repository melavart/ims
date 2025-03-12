export const inventory = [
    {
        id: 1,
        name: "JN5148-EK010 Evaluation Kit",
        location: "ZI-5006",
        stock_type: "Individual",
        stock: [
            {
                id: 1,
                state: "Perfect",
                borrowed: "Available"
            },
            {
                id: 2,
                state: "Damaged",
                borrowed: "Borrowed"
            },
            {
                id: 3,
                state: "Broken",
                borrowed: "SelfBorrowed"
            }
        ],
        variables: [
            {
                name: "Voltage (V)",
                value: "5"
            },
            {
                name: "Amperage (A)",
                value: "0.5"
            }
        ]
    },
    {
        id: 2,
        name: "AC-DC adapter",
        location: "ZI-5006",
        stock_type: "Infinite",
        stock: [
            {
                id: 4
            }
        ],
        variables: []
    },
    {
        id: 3,
        name: "AQUARIAN AUDIO Hydrophone",
        location: "ZI-5006",
        stock_type: "Grouped",
        stock: [
            {
                id: 5,
                available: 10,
                total: 25
            }
        ],
        variables: []
    }
]