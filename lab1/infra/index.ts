import * as pulumi from "@pulumi/pulumi";
import * as aws from "@pulumi/aws";
import * as awsx from "@pulumi/awsx";

const cfg = new pulumi.Config();
const dbPassword = cfg.requireSecret("dbPassword");
const jwtSecret  = cfg.requireSecret("jwtSecret");

const project = pulumi.getProject();
const stack   = pulumi.getStack();
const name    = (s: string) => `${project}-${stack}-${s}`;

// ---------- VPC ----------
const vpc = new awsx.ec2.Vpc(name("vpc"), {
    numberOfAvailabilityZones: 2,
    natGateways: { strategy: "Single" },
});

// ---------- ECR repositories ----------
const backendRepo  = new awsx.ecr.Repository(name("backend"),  { forceDelete: true });
const frontendRepo = new awsx.ecr.Repository(name("frontend"), { forceDelete: true });

// Build & push images straight from local Dockerfiles.
const backendImage = new awsx.ecr.Image(name("backend-img"), {
    repositoryUrl: backendRepo.url,
    context: "../backend",
    platform: "linux/amd64",
});
const frontendImage = new awsx.ecr.Image(name("frontend-img"), {
    repositoryUrl: frontendRepo.url,
    context: "../frontend",
    platform: "linux/amd64",
});

// ---------- RDS PostgreSQL ----------
const dbSg = new aws.ec2.SecurityGroup(name("db-sg"), {
    vpcId: vpc.vpcId,
    description: "RDS Postgres",
    egress: [{ protocol: "-1", fromPort: 0, toPort: 0, cidrBlocks: ["0.0.0.0/0"] }],
});

const dbSubnetGroup = new aws.rds.SubnetGroup(name("db-subnets"), {
    subnetIds: vpc.privateSubnetIds,
});

const db = new aws.rds.Instance(name("db"), {
    engine: "postgres",
    engineVersion: "16",
    instanceClass: "db.t4g.micro",
    allocatedStorage: 20,
    dbName: "testing",
    username: "postgres",
    password: dbPassword,
    dbSubnetGroupName: dbSubnetGroup.name,
    vpcSecurityGroupIds: [dbSg.id],
    skipFinalSnapshot: true,
    publiclyAccessible: false,
});

// ---------- ECS Cluster + ALB ----------
const cluster = new aws.ecs.Cluster(name("cluster"));

const albSg = new aws.ec2.SecurityGroup(name("alb-sg"), {
    vpcId: vpc.vpcId,
    ingress: [{ protocol: "tcp", fromPort: 80, toPort: 80, cidrBlocks: ["0.0.0.0/0"] }],
    egress:  [{ protocol: "-1", fromPort: 0,  toPort: 0,  cidrBlocks: ["0.0.0.0/0"] }],
});

const svcSg = new aws.ec2.SecurityGroup(name("svc-sg"), {
    vpcId: vpc.vpcId,
    ingress: [
        { protocol: "tcp", fromPort: 80,   toPort: 80,   securityGroups: [albSg.id] },
        { protocol: "tcp", fromPort: 8080, toPort: 8080, securityGroups: [albSg.id] },
        // service-to-service inside the SG (frontend -> backend)
        { protocol: "tcp", fromPort: 0,    toPort: 65535, self: true },
    ],
    egress: [{ protocol: "-1", fromPort: 0, toPort: 0, cidrBlocks: ["0.0.0.0/0"] }],
});

// Allow ECS tasks to reach Postgres
new aws.ec2.SecurityGroupRule(name("db-from-svc"), {
    type: "ingress",
    fromPort: 5432, toPort: 5432, protocol: "tcp",
    securityGroupId: dbSg.id,
    sourceSecurityGroupId: svcSg.id,
});

const alb = new awsx.lb.ApplicationLoadBalancer(name("alb"), {
    securityGroups: [albSg.id],
    subnetIds: vpc.publicSubnetIds,
    defaultTargetGroup: { port: 80, protocol: "HTTP", healthCheck: { path: "/" } },
});

// ---------- Backend service (private; reachable from frontend by service-discovery DNS) ----------
const backendTg = new aws.lb.TargetGroup(name("backend-tg"), {
    port: 8080,
    protocol: "HTTP",
    targetType: "ip",
    vpcId: vpc.vpcId,
    healthCheck: { path: "/api/subjects", matcher: "200,401" }, // 401 also means alive
});

new aws.lb.ListenerRule(name("backend-rule"), {
    listenerArn: alb.listener.arn,
    priority: 10,
    actions: [{ type: "forward", targetGroupArn: backendTg.arn }],
    conditions: [{ pathPattern: { values: ["/api/*"] } }],
});

new awsx.ecs.FargateService(name("backend-svc"), {
    cluster: cluster.arn,
    networkConfiguration: {
        subnets: vpc.privateSubnetIds,
        securityGroups: [svcSg.id],
        assignPublicIp: false,
    },
    desiredCount: 1,
    taskDefinitionArgs: {
        container: {
            name: "backend",
            image: backendImage.imageUri,
            cpu: 512,
            memory: 1024,
            essential: true,
            portMappings: [{ containerPort: 8080, targetGroup: backendTg }],
            environment: [
                { name: "DB_URL", value: pulumi.interpolate`jdbc:postgresql://${db.address}:5432/testing` },
                { name: "DB_USER", value: "postgres" },
                { name: "DB_PASSWORD", value: dbPassword },
                { name: "JWT_SECRET",  value: jwtSecret  },
                { name: "JWT_ISSUER",  value: "lab1-testing" },
                { name: "JWT_TTLMINUTES", value: "120" },
            ],
        },
    },
});

// ---------- Frontend service (nginx, default ALB target) ----------
new awsx.ecs.FargateService(name("frontend-svc"), {
    cluster: cluster.arn,
    networkConfiguration: {
        subnets: vpc.privateSubnetIds,
        securityGroups: [svcSg.id],
        assignPublicIp: false,
    },
    desiredCount: 1,
    taskDefinitionArgs: {
        container: {
            name: "frontend",
            image: frontendImage.imageUri,
            cpu: 256,
            memory: 512,
            essential: true,
            portMappings: [{ containerPort: 80, targetGroup: alb.defaultTargetGroup }],
        },
    },
});

// ---------- Outputs ----------
export const url           = pulumi.interpolate`http://${alb.loadBalancer.dnsName}`;
export const backendImageUri  = backendImage.imageUri;
export const frontendImageUri = frontendImage.imageUri;
export const dbEndpoint    = db.address;
