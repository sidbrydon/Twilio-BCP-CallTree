import React from 'react';
import { List, Edit, Datagrid, 
    SimpleForm, BooleanField,
    TextInput, Create, NumberField,
    BooleanInput } from 'react-admin';

import { validatePhoneNumber } from './shared/constants';

export const NumberList = props => (
    <List {...props}>
        <Datagrid rowClick="edit">
            <NumberField source="twilioNumber" />
            <BooleanField source="isAvailable" />
        </Datagrid>
    </List>
);

export const NumberCreate = props => (
    <Create {...props}>
        <SimpleForm>
            <TextInput source="twilioNumber" validate={validatePhoneNumber}/>
            <BooleanInput source="isAvailable" />
        </SimpleForm>
    </Create>
);

export const NumberEdit = props => (
    <Edit {...props}>
        <SimpleForm>
            <TextInput source="id" />
            <TextInput source="twilioNumber" validate={validatePhoneNumber}/>
            <BooleanInput source="isAvailable" />
        </SimpleForm>
    </Edit>
);
