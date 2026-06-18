import { required, regex } from 'react-admin';

export const validatePhoneNumber = [required(), regex(/\+[0-9]/, 'Must be in format +9999999')];

export const roleChoices = [
    { id: 'CHAMPION', name: 'Champion' },
    { id: 'MANAGER', name: 'Manager' },
    { id: 'LEADER', name: 'Leader' },
    { id: 'REPORTER', name: 'Reporter' },
];
