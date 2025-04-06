export const pages = [
    {
        url: '/',
        text: 'Home',
        additional: [],
        subPages: null,
        required: null
    },
    {
        url: '/inventory',
        text: 'Inventory',
        additional: ['/inventory/*'],
        subPages: null,
        required: null
    },
    {
        url: '/supervision',
        text: 'Supervision',
        additional: [],
        subPages: null,
        required: null
    },
    {
        url: '/orders',
        text: 'Orders',
        additional: [],
        subPages: null,
        required: "admin"
    },
    {
        url: null,
        text: 'Manage',
        additional: [],
        subPages: [
            {
                url: '/manage/create-item',
                text: 'Create item',
                additional: []
            },
            {
                url: '/manage/categories',
                text: 'Manage categories',
                additional: ['/manage/categories/*']
            },
            {
                url: '/manage/users',
                text: 'Manage users',
                additional: ['/manage/users/*']
            }
        ],
        required: "admin"
    }
];
