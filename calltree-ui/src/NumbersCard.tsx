import React, { FC } from 'react';
import DialpadIcon from '@material-ui/icons/Dialpad';

import StatCard from './StatCard';

interface Props {
    value?: number;
}

const NumbersCard: FC<Props> = ({ value }) => (
    <StatCard
        value={value}
        title="Total Twilio Numbers"
        icon={DialpadIcon}
        bgColor="#31708f"
        marginLeft="1em"
    />
);

export default NumbersCard;
