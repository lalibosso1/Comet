using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace Concierge.Infrastructure.Migrations;

public partial class PasswordAuthentication : Migration
{
    protected override void Up(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.Sql("UPDATE \"Users\" SET \"Email\" = lower(trim(\"Email\"));");

        migrationBuilder.DropIndex(name: "IX_Users_GoogleSubject", table: "Users");
        migrationBuilder.DropIndex(name: "IX_Users_Email", table: "Users");
        migrationBuilder.DropColumn(name: "GoogleSubject", table: "Users");
        migrationBuilder.DropColumn(name: "PictureUrl", table: "Users");
        migrationBuilder.AddColumn<string>(
            name: "PasswordHash",
            table: "Users",
            type: "text",
            nullable: true
        );
        migrationBuilder.CreateIndex(
            name: "IX_Users_Email",
            table: "Users",
            column: "Email",
            unique: true
        );
    }

    protected override void Down(MigrationBuilder migrationBuilder)
    {
        migrationBuilder.DropIndex(name: "IX_Users_Email", table: "Users");
        migrationBuilder.DropColumn(name: "PasswordHash", table: "Users");
        migrationBuilder.AddColumn<string>(
            name: "GoogleSubject",
            table: "Users",
            type: "text",
            nullable: false,
            defaultValueSql: "'legacy-' || gen_random_uuid()::text"
        );
        migrationBuilder.AddColumn<string>(
            name: "PictureUrl",
            table: "Users",
            type: "text",
            nullable: true
        );
        migrationBuilder.CreateIndex(name: "IX_Users_Email", table: "Users", column: "Email");
        migrationBuilder.CreateIndex(
            name: "IX_Users_GoogleSubject",
            table: "Users",
            column: "GoogleSubject",
            unique: true
        );
    }
}
