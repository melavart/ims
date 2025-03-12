export const pages = [
    {
        url: '/home',
        text: 'Home',
        additional: [],
        subPages: null
    },
    {
        url: '/inventory',
        text: 'Inventory',
        additional: ['/inventory/*'],
        subPages: null
    },
    {
        url: '/orders',
        text: 'Orders',
        additional: [],
        subPages: null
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
        ]
    }
];
