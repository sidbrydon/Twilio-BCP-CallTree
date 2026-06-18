import React, { ComponentType, FC } from 'react';
import Card from '@material-ui/core/Card';
import { makeStyles } from '@material-ui/core/styles';
import Typography from '@material-ui/core/Typography';
import { SvgIconProps } from '@material-ui/core/SvgIcon';

import CardIcon from './CardIcon';

interface Props {
    value?: number;
    title: string;
    icon: ComponentType<SvgIconProps>;
    bgColor: string;
    marginLeft?: string;
    marginRight?: string;
}

const useStyles = makeStyles({
    main: {
        flex: '1',
        marginTop: 20,
    },
    card: {
        overflow: 'inherit',
        textAlign: 'right',
        padding: 16,
        minHeight: 52,
    },
    title: {},
});

const StatCard: FC<Props> = ({ value, title, icon: Icon, bgColor, marginLeft, marginRight }) => {
    const classes = useStyles();
    return (
        <div className={classes.main} style={{ marginLeft, marginRight }}>
            <CardIcon Icon={Icon} bgColor={bgColor} />
            <Card className={classes.card}>
                <Typography className={classes.title} color="textSecondary">
                    {title}
                </Typography>
                <Typography variant="h5" component="h2">
                    {value}
                </Typography>
            </Card>
        </div>
    );
};

export default StatCard;
