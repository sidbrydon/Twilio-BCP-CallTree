import React from 'react';
import { List, Edit, Datagrid, TextField, 
    SimpleForm, ReferenceField, required,
    TextInput, SelectInput, Create,
    ReferenceInput } from 'react-admin';

import { validatePhoneNumber, roleChoices } from './shared/constants';

export const FullNameField = ({ record = {} }) => <span>{record.firstName} {record.lastName}</span>;
FullNameField.defaultProps = { label: 'Name' };

export const ContactList = props => (
    <List {...props}>
        <Datagrid rowClick="edit">
            <TextField source="firstName" />
            <TextField source="lastName" />
            <TextField source="phoneNumber" />
            <TextField source="role" />
            <ReferenceField source="pointOfContactId" reference="contacts"><FullNameField source="firstName" /></ReferenceField>
        </Datagrid>
    </List>
);

export const ContactEdit = props => (
    <Edit {...props}>
        <SimpleForm>
            <TextInput source="firstName" />
            <TextInput source="lastName" />
            <TextInput source="phoneNumber" validate={validatePhoneNumber} />
            <SelectInput source="role" choices={roleChoices}/>
            <ReferenceInput
                source="pointOfContactId"
                reference="contacts">
                <SelectInput optionText="firstName"/>
            </ReferenceInput>
        </SimpleForm>
    </Edit>
);

export const ContactCreate = props => (
    <Create {...props}>
        <SimpleForm redirect ="list">
            <TextInput source="firstName" validate={[required()]} />
            <TextInput source="lastName"  validate={[required()]} />
            <TextInput source="phoneNumber" validate={validatePhoneNumber} />
            <SelectInput source="role" choices={roleChoices} validate={[required()]} />
            <ReferenceInput
                source="pointOfContactId"
                reference="contacts">
                <SelectInput optionText="firstName"/>
            </ReferenceInput>
        </SimpleForm>
    </Create>
);
